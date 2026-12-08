package ec.edu.monster.datos;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.servicios.ExcepcionServicio;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Singleton de acceso a la base de datos en la nube (MySQL 8.4 en AWS RDS, por el túnel SSM en
 * 127.0.0.1:3307). Lee db.properties una sola vez y mantiene un pool HikariCP: cada llamada a
 * {@link #obtenerConexion()} entrega una conexión del pool que el llamador cierra (la devuelve al
 * pool). No se comparte una única conexión porque cada transacción (commit/rollback, FOR UPDATE)
 * necesita la suya.
 *
 * <p>Por qué un pool: abrir una conexión nueva a RDS a través del túnel tarda; y si llegan más
 * peticiones simultáneas que conexiones, Hikari hace ESPERAR a la petición (hasta 20 s) en vez de
 * fallar.
 *
 * @author carlo
 */
public final class ConexionBD {

    private static final Logger LOG = Logger.getLogger(ConexionBD.class.getName());
    private static final String ARCHIVO = "/db.properties";

    private final HikariDataSource pool;

    /**
     * Si la configuración falla no se lanza la excepción aquí (rompería la carga de la clase): el
     * pool queda nulo y cada obtenerConexion responde SYS-001.
     */
    private ConexionBD() {
        HikariDataSource creado = null;
        Properties propiedades = new Properties();
        try (InputStream entrada = ConexionBD.class.getResourceAsStream(ARCHIVO)) {
            if (entrada == null) {
                LOG.log(Level.SEVERE, "No se encontró {0} en el classpath (copiar db.properties.example)", ARCHIVO);
            } else {
                propiedades.load(entrada);
                HikariConfig config = new HikariConfig();
                config.setDriverClassName("com.mysql.cj.jdbc.Driver");
                config.setJdbcUrl(propiedades.getProperty("db.url"));
                config.setUsername(propiedades.getProperty("db.usuario"));
                config.setPassword(propiedades.getProperty("db.clave"));
                config.setMaximumPoolSize(Integer.parseInt(propiedades.getProperty("db.pool.maximo", "10")));
                config.setMinimumIdle(1);
                config.setConnectionTimeout(20_000);
                config.setIdleTimeout(300_000);
                config.setMaxLifetime(1_200_000);
                config.setPoolName("EurekaNubeSOAP");
                // No falla al desplegar si la BD (o el túnel) todavía no está disponible
                config.setInitializationFailTimeout(-1);
                creado = new HikariDataSource(config);
            }
        } catch (IOException | RuntimeException e) {
            LOG.log(Level.SEVERE, "No se pudo configurar la conexión a la base de datos", e);
        }
        pool = creado;
    }

    /**
     * Holder estático: la JVM crea la instancia una sola vez, al primer uso, y de forma segura
     * entre hilos.
     */
    private static final class Holder {

        private static final ConexionBD INSTANCIA = new ConexionBD();
    }

    public static ConexionBD getInstancia() {
        return Holder.INSTANCIA;
    }

    public Connection obtenerConexion() throws ExcepcionServicio {
        if (pool == null) {
            throw new ExcepcionServicio(CodigoError.SYS_001);
        }
        try {
            return pool.getConnection();
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "No se pudo conectar a la base de datos: {0}", e.getMessage());
            throw new ExcepcionServicio(CodigoError.SYS_001, e);
        }
    }

    /** Cierra el pool (al replegar la aplicación). */
    public void cerrar() {
        if (pool != null && !pool.isClosed()) {
            pool.close();
        }
    }
}
