package ec.edu.monster.datos;

import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.servicios.ExcepcionServicio;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Singleton de acceso a ticketpremiumdb (AWS RDS por el túnel). Lee
 * db.properties una vez; cada llamada entrega una conexión nueva que el
 * llamador cierra, porque cada transacción (commit/rollback, FOR UPDATE)
 * necesita la suya.
 *
 * @author Mateo Criollo
 */
public final class ConexionBD {

    private static final Logger LOG = Logger.getLogger(ConexionBD.class.getName());
    private static final String ARCHIVO = "/db.properties";
    // Códigos de error de MySQL por restricciones
    private static final int DUPLICADO = 1062;
    private static final int PADRE_EN_USO = 1451;
    private static final int PADRE_INEXISTENTE = 1452;

    private final Properties propiedades = new Properties();

    private ConexionBD() {
        try (InputStream entrada = ConexionBD.class.getResourceAsStream(ARCHIVO)) {
            if (entrada == null) {
                LOG.log(Level.SEVERE, "No se encontró {0} en el classpath", ARCHIVO);
            } else {
                propiedades.load(entrada);
            }
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (IOException | ClassNotFoundException e) {
            LOG.log(Level.SEVERE, "No se pudo cargar la configuración de la base de datos", e);
        }
    }

    private static final class Holder {

        private static final ConexionBD INSTANCIA = new ConexionBD();
    }

    public static ConexionBD getInstancia() {
        return Holder.INSTANCIA;
    }

    /**
     * Otras propiedades de db.properties (URL y clave de la Federación y del banco).
     */
    public String propiedad(String nombre) {
        return propiedades.getProperty(nombre, "").trim();
    }

    /**
     * Operación sobre una conexión; puede lanzar SQLException o ExcepcionServicio.
     */
    @FunctionalInterface
    public interface Operacion<T> {

        T ejecutar(Connection cn) throws SQLException, ExcepcionServicio;
    }

    /**
     * Ejecuta la operación en una transacción: commit si termina bien,
     * rollback ante cualquier error. Una violación de clave o de referencia se
     * informa como REG-002/003/004; cualquier otro SQLException como SYS-001.
     */
    public <T> T transaccion(Operacion<T> operacion) throws ExcepcionServicio {
        try (Connection cn = obtenerConexion()) {
            cn.setAutoCommit(false);
            try {
                T resultado = operacion.ejecutar(cn);
                cn.commit();
                return resultado;
            } catch (SQLException | ExcepcionServicio | RuntimeException e) {
                cn.rollback();
                throw e;
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new ExcepcionServicio(switch (e.getErrorCode()) {
                case DUPLICADO -> CodigoError.REG_002;
                case PADRE_EN_USO -> CodigoError.REG_003;
                case PADRE_INEXISTENTE -> CodigoError.REG_004;
                default -> CodigoError.DATA_001;
            }, e);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error de base de datos", e);
            throw new ExcepcionServicio(CodigoError.SYS_001, e);
        }
    }

    public Connection obtenerConexion() throws ExcepcionServicio {
        String url = propiedades.getProperty("db.url");
        if (url == null) {
            throw new ExcepcionServicio(CodigoError.SYS_001);
        }
        try {
            return DriverManager.getConnection(url, propiedades.getProperty("db.usuario"),
                    propiedades.getProperty("db.clave"));
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "No se pudo conectar a la base de datos: {0}", e.getMessage());
            throw new ExcepcionServicio(CodigoError.SYS_001, e);
        }
    }
}
