package ec.edu.monster.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/**
 * Configuración de la aplicación, leída de db.properties (src/main/resources, NO se sube al repo;
 * la plantilla es db.properties.example). Una propiedad del sistema con el mismo nombre tiene
 * prioridad, por ejemplo -Ddb.url=... en las JVM options de Payara.
 *
 * <p>Aquí está TODO lo que cambia entre MySQL local y AWS RDS: nadie más debe leer
 * db.properties ni escribir URLs de base de datos en el código.
 */
public final class Configuracion {

    public static final String ARCHIVO = "db.properties";

    private static final Properties PROPIEDADES = cargar();

    private Configuracion() {
    }

    private static Properties cargar() {
        Properties propiedades = new Properties();
        try (InputStream entrada = Configuracion.class.getClassLoader().getResourceAsStream(ARCHIVO)) {
            if (entrada != null) {
                propiedades.load(entrada);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer " + ARCHIVO, e);
        }
        return propiedades;
    }

    /** Valor de la propiedad (primero -D, luego db.properties) o null si no existe. */
    public static String valor(String nombre) {
        String valor = System.getProperty(nombre);
        if (valor == null || valor.isBlank()) {
            valor = PROPIEDADES.getProperty(nombre);
        }
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    public static String valor(String nombre, String porDefecto) {
        String valor = valor(nombre);
        return valor == null ? porDefecto : valor;
    }

    public static String urlBaseDatos() {
        return valor("db.url");
    }

    public static String usuarioBaseDatos() {
        return valor("db.usuario");
    }

    public static String claveBaseDatos() {
        return valor("db.clave");
    }

    /** true habilita /dev/login (entrar sin clave). Debe ser false en la entrega. */
    public static boolean modoDesarrollo() {
        return Boolean.parseBoolean(valor("app.modoDesarrollo", "false"));
    }

    /** URL sin usuario ni clave, para mostrar en /estado y en los registros. */
    public static String urlSinCredenciales() {
        String url = urlBaseDatos();
        if (url == null) {
            return "(sin configurar: falta db.url en " + ARCHIVO + ")";
        }
        int consulta = url.indexOf('?');
        return consulta < 0 ? url : url.substring(0, consulta);
    }
}
