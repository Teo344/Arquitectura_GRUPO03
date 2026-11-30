package ec.edu.monster.config;

import jakarta.persistence.Entity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceConfiguration;
import jakarta.persistence.PersistenceUnitTransactionType;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.JarURLConnection;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import org.hibernate.jpa.HibernatePersistenceProvider;

/**
 * Única fábrica de EntityManager de la aplicación (Hibernate, RESOURCE_LOCAL).
 *
 * <p><b>Por qué no hay META-INF/persistence.xml:</b> Payara procesa cualquier persistence.xml
 * del WAR con su propio contenedor JPA (EclipseLink) y falla al desplegar con Hibernate. Por
 * eso la unidad se arma aquí con la API estándar de JPA 3.2 ({@link PersistenceConfiguration}).
 *
 * <p><b>Entidades:</b> se registran SOLAS todas las clases con {@code @Entity} del paquete
 * {@value #PAQUETE_ENTIDADES}. Para agregar una tabla basta con crear la entidad en ese
 * paquete; NO hay que editar este archivo.
 *
 * <p><b>Conexión:</b> URL, usuario y clave vienen de {@link Configuracion} (db.properties).
 * Al crear la fábrica, Hibernate valida (hbm2ddl=validate) que cada entidad coincida con su
 * tabla y NUNCA modifica el esquema. Si falta una tabla, el error aparece aquí y en /estado.
 *
 * <p>Uso en los servicios:
 * <pre>
 *   List&lt;Cuenta&gt; cuentas = JpaUtil.consultar(em -&gt; repositorio.listarPorCliente(em, codigo));
 *   Pago pago = JpaUtil.enTransaccion(em -&gt; { ...; return pago; });   // commit o rollback
 * </pre>
 */
public final class JpaUtil {

    public static final String UNIDAD = "EurekaBankPU";
    public static final String PAQUETE_ENTIDADES = "ec.edu.monster.model";

    private static volatile EntityManagerFactory fabrica;

    private JpaUtil() {
    }

    public static EntityManagerFactory fabrica() {
        EntityManagerFactory actual = fabrica;
        if (actual == null) {
            synchronized (JpaUtil.class) {
                actual = fabrica;
                if (actual == null) {
                    actual = crearFabrica();
                    fabrica = actual;
                }
            }
        }
        return actual;
    }

    private static EntityManagerFactory crearFabrica() {
        if (Configuracion.urlBaseDatos() == null) {
            throw new IllegalStateException("Falta db.url: copie db.properties.example como "
                    + "src/main/resources/db.properties y complete la conexión.");
        }
        PersistenceConfiguration unidad = new PersistenceConfiguration(UNIDAD)
                .provider(HibernatePersistenceProvider.class.getName())
                .transactionType(PersistenceUnitTransactionType.RESOURCE_LOCAL)
                .property(PersistenceConfiguration.JDBC_DRIVER, "com.mysql.cj.jdbc.Driver")
                .property(PersistenceConfiguration.JDBC_URL, Configuracion.urlBaseDatos())
                .property(PersistenceConfiguration.JDBC_USER, Configuracion.usuarioBaseDatos())
                .property(PersistenceConfiguration.JDBC_PASSWORD, Configuracion.claveBaseDatos())
                .property("hibernate.hbm2ddl.auto", "validate")
                .property("hibernate.show_sql", Configuracion.valor("app.mostrarSql", "false"))
                .property("hibernate.format_sql", "true")
                // Pool HikariCP: si las conexiones están ocupadas, la petición ESPERA (hasta 20 s) en
                // vez de fallar. 10 conexiones alcanzan para la RDS mínima del grupo.
                .property("hibernate.connection.provider_class",
                        "org.hibernate.hikaricp.internal.HikariCPConnectionProvider")
                .property("hibernate.hikari.maximumPoolSize", Configuracion.valor("db.pool.maximo", "10"))
                .property("hibernate.hikari.minimumIdle", "1")
                .property("hibernate.hikari.connectionTimeout", "20000")
                .property("hibernate.hikari.idleTimeout", "300000")
                .property("hibernate.hikari.maxLifetime", "1200000")
                .property("hibernate.hikari.poolName", "EurekaBankMashup");
        for (Class<?> entidad : buscarEntidades()) {
            unidad.managedClass(entidad);
        }
        // Se llama al proveedor directamente: en Payara, Persistence.createEntityManagerFactory
        // podría elegir EclipseLink.
        return new HibernatePersistenceProvider().createEntityManagerFactory(unidad);
    }

    /** Clases con @Entity del paquete de entidades (carpeta WEB-INF/classes o un .jar). */
    static List<Class<?>> buscarEntidades() {
        ClassLoader cargador = JpaUtil.class.getClassLoader();
        String carpeta = PAQUETE_ENTIDADES.replace('.', '/');
        List<String> nombres = new ArrayList<>();
        try {
            Enumeration<URL> ubicaciones = cargador.getResources(carpeta);
            while (ubicaciones.hasMoreElements()) {
                URL ubicacion = ubicaciones.nextElement();
                if ("jar".equals(ubicacion.getProtocol())) {
                    JarURLConnection conexion = (JarURLConnection) ubicacion.openConnection();
                    conexion.setUseCaches(false);
                    try (JarFile jar = conexion.getJarFile()) {
                        jar.stream().map(JarEntry::getName)
                                .filter(n -> n.startsWith(carpeta + "/") && n.endsWith(".class")
                                        && n.indexOf('/', carpeta.length() + 1) < 0)
                                .forEach(n -> nombres.add(n.substring(carpeta.length() + 1)));
                    }
                } else {
                    File[] archivos = Path.of(ubicacion.toURI()).toFile().listFiles();
                    for (File archivo : archivos == null ? new File[0] : archivos) {
                        if (archivo.isFile() && archivo.getName().endsWith(".class")) {
                            nombres.add(archivo.getName());
                        }
                    }
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudieron buscar las entidades", e);
        } catch (URISyntaxException e) {
            throw new IllegalStateException("No se pudieron buscar las entidades", e);
        }
        List<Class<?>> entidades = new ArrayList<>();
        for (String nombre : nombres) {
            String clase = PAQUETE_ENTIDADES + "." + nombre.substring(0, nombre.length() - ".class".length());
            try {
                Class<?> tipo = Class.forName(clase, false, cargador);
                if (tipo.isAnnotationPresent(Entity.class)) {
                    entidades.add(tipo);
                }
            } catch (ClassNotFoundException e) {
                throw new IllegalStateException("No se pudo cargar " + clase, e);
            }
        }
        return entidades;
    }

    /** EntityManager nuevo: quien lo pide lo cierra (try-with-resources o finally). */
    public static EntityManager nuevoEntityManager() {
        return fabrica().createEntityManager();
    }

    /** Mismo nombre que en el código del taller (JpaUtil.getEntityManager()). */
    public static EntityManager getEntityManager() {
        return nuevoEntityManager();
    }

    /** Consulta de solo lectura: abre y cierra el EntityManager. */
    public static <T> T consultar(Function<EntityManager, T> trabajo) {
        try (EntityManager em = nuevoEntityManager()) {
            return trabajo.apply(em);
        }
    }

    /**
     * Ejecuta el trabajo en UNA transacción: commit si termina bien, rollback si lanza cualquier
     * excepción (que se vuelve a lanzar). Es la base de las operaciones ACID (depósito, retiro,
     * pago QR): todo lo que se haga con el mismo em se confirma o se deshace junto.
     */
    public static <T> T enTransaccion(Function<EntityManager, T> trabajo) {
        try (EntityManager em = nuevoEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            try {
                T resultado = trabajo.apply(em);
                tx.commit();
                return resultado;
            } catch (RuntimeException | Error e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    /** Igual que enTransaccion, para trabajos que no devuelven nada (evita la ambigüedad de lambdas). */
    public static void ejecutarEnTransaccion(Consumer<EntityManager> trabajo) {
        enTransaccion(em -> {
            trabajo.accept(em);
            return null;
        });
    }

    /** Lo llama CierreAplicacion al replegar la aplicación. */
    public static void cerrar() {
        EntityManagerFactory actual = fabrica;
        fabrica = null;
        if (actual != null && actual.isOpen()) {
            actual.close();
        }
    }
}
