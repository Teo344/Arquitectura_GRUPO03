package ec.edu.monster.servicios;

import ec.edu.monster.datos.ConexionBD;
import ec.edu.monster.modelo.CodigoError;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Ejecuta un trabajo en UNA transacción JDBC (RN-07, RNF-008): autoCommit desactivado, commit si
 * termina bien y rollback de TODO ante cualquier error. Un error de negocio (ExcepcionServicio) se
 * vuelve a lanzar tal cual; un error de base de datos o inesperado se registra en el log y se
 * responde SYS-001. Lo usan las transacciones bancarias y el pago con QR.
 *
 * @author carlo
 */
public final class Transacciones {

    private static final Logger LOG = Logger.getLogger(Transacciones.class.getName());

    @FunctionalInterface
    public interface Trabajo<T> {

        T ejecutar(Connection cn) throws SQLException, ExcepcionServicio;
    }

    /** Consulta sin transacción explícita (autoCommit). */
    @FunctionalInterface
    public interface Consulta<T> {

        T ejecutar(Connection cn) throws SQLException, ExcepcionServicio;
    }

    private Transacciones() {
    }

    public static <T> T enTransaccion(Trabajo<T> trabajo) throws ExcepcionServicio {
        try (Connection cn = ConexionBD.getInstancia().obtenerConexion()) {
            cn.setAutoCommit(false);
            try {
                T resultado = trabajo.ejecutar(cn);
                cn.commit();
                return resultado;
            } catch (ExcepcionServicio | SQLException | RuntimeException e) {
                revertir(cn);
                throw e;
            } finally {
                cn.setAutoCommit(true);
            }
        } catch (SQLException | RuntimeException e) {
            LOG.log(Level.SEVERE, "Transacción revertida por un error del sistema", e);
            throw new ExcepcionServicio(CodigoError.SYS_001, e);
        }
    }

    public static <T> T consultar(Consulta<T> consulta) throws ExcepcionServicio {
        try (Connection cn = ConexionBD.getInstancia().obtenerConexion()) {
            return consulta.ejecutar(cn);
        } catch (SQLException | RuntimeException e) {
            LOG.log(Level.SEVERE, "Error de base de datos en una consulta", e);
            throw new ExcepcionServicio(CodigoError.SYS_001, e);
        }
    }

    private static void revertir(Connection cn) {
        try {
            cn.rollback();
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "No se pudo revertir la transacción", e);
        }
    }
}
