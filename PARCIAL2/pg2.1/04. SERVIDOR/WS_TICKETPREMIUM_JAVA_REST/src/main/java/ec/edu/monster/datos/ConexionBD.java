package ec.edu.monster.datos;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.servicios.ExcepcionServicio;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Singleton de acceso a TicketPremiumDB (SQL Server). Lee db.properties una sola vez y mantiene un pool
 * HikariCP: cada llamada a {@link #obtenerConexion()} entrega una conexión que el llamador cierra
 * (la devuelve al pool). Cada transacción necesita la suya.
 *
 * @author carlo
 */
public final class ConexionBD {

    private static final Logger LOG = Logger.getLogger(ConexionBD.class.getName());
    private static final String ARCHIVO = "/db.properties";

    private final Properties propiedades = new Properties();
    private final HikariDataSource pool;

    /**
     * Si la configuración falla no se lanza la excepción aquí (rompería la carga de la clase): el
     * pool queda nulo y cada obtenerConexion responde SYS-001.
     */
    private ConexionBD() {
        HikariDataSource creado = null;
        try (InputStream entrada = ConexionBD.class.getResourceAsStream(ARCHIVO)) {
            if (entrada == null) {
                LOG.log(Level.SEVERE, "No se encontró {0} en el classpath (copiar db.properties.example)", ARCHIVO);
            } else {
                propiedades.load(new InputStreamReader(entrada, StandardCharsets.UTF_8));
                HikariConfig config = new HikariConfig();
                config.setDriverClassName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
                config.setJdbcUrl(propiedades.getProperty("db.url"));
                config.setUsername(propiedades.getProperty("db.usuario"));
                config.setPassword(propiedades.getProperty("db.clave"));
                config.setMaximumPoolSize(Integer.parseInt(propiedades.getProperty("db.pool.maximo", "10")));
                config.setMinimumIdle(1);
                config.setConnectionTimeout(20_000);
                config.setIdleTimeout(300_000);
                config.setMaxLifetime(1_200_000);
                config.setTransactionIsolation("TRANSACTION_READ_COMMITTED");
                config.setPoolName("WS_TICKETPREMIUM_JAVA_REST");
                // No falla al desplegar si la BD (o el túnel) todavía no está disponible
                config.setInitializationFailTimeout(-1);
                creado = new HikariDataSource(config);
            }
        } catch (IOException | RuntimeException e) {
            LOG.log(Level.SEVERE, "No se pudo configurar la conexión a la base de datos", e);
        }
        pool = creado;
    }

    /** Holder estático: la JVM crea la instancia una sola vez, al primer uso y sin carreras entre hilos. */
    private static final class Holder {

        private static final ConexionBD INSTANCIA = new ConexionBD();
    }

    public static ConexionBD getInstancia() {
        return Holder.INSTANCIA;
    }

    /** Otro valor de db.properties (las claves de API), o null si falta o está vacío. */
    public String propiedad(String nombre) {
        String valor = propiedades.getProperty(nombre, "").strip();
        return valor.isEmpty() ? null : valor;
    }

    public Connection obtenerConexion() {
        if (pool == null) {
            throw new ExcepcionServicio(CodigoError.SYS_001);
        }
        try {
            return pool.getConnection();
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "No se pudo conectar a la base de datos: {0}", e.getMessage());
            throw new ExcepcionServicio(CodigoError.SYS_001);
        }
    }

    /** Cierra el pool (al replegar la aplicación). */
    public void cerrar() {
        if (pool != null && !pool.isClosed()) {
            pool.close();
        }
    }
}
