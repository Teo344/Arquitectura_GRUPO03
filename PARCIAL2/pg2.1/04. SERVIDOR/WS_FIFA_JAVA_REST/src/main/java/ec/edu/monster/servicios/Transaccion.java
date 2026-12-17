package ec.edu.monster.servicios;

import ec.edu.monster.datos.ConexionBD;
import ec.edu.monster.datos.UtilSql;
import ec.edu.monster.modelo.CodigoError;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Ejecuta un trabajo en una transacción JDBC (READ COMMITTED): commit si termina, rollback si
 * falla. Un error de la base que no sea de negocio responde SYS-001; un deadlock (1205) se reintenta
 * una vez y una clave única repetida se lanza como {@link ExcepcionDuplicado}.
 *
 * @author carlo
 */
public final class Transaccion {

    private static final Logger LOG = Logger.getLogger(Transaccion.class.getName());

    @FunctionalInterface
    public interface Trabajo<T> {

        T ejecutar(Connection cn) throws SQLException;
    }

    /** Otra petición registró la misma clave a la vez; el servicio decide qué responder. */
    public static class ExcepcionDuplicado extends RuntimeException {

        public ExcepcionDuplicado(SQLException causa) {
            super(causa.getMessage(), causa);
        }
    }

    private Transaccion() {
    }

    public static <T> T ejecutar(Trabajo<T> trabajo) {
        try {
            return intentar(trabajo);
        } catch (SQLException e) {
            if (!UtilSql.esDeadlock(e)) {
                throw traducir(e);
            }
            LOG.warning("Deadlock: se reintenta la transacción");
        }
        try {
            return intentar(trabajo);
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    /** Consultas o una sola sentencia, sin transacción explícita (autoCommit). */
    public static <T> T consultar(Trabajo<T> consulta) {
        try (Connection cn = ConexionBD.getInstancia().obtenerConexion()) {
            return consulta.ejecutar(cn);
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    /** La hora del servidor de base de datos, la misma que usan los DAO con SYSDATETIME(). */
    public static LocalDateTime ahora(Connection cn) throws SQLException {
        return UtilSql.uno(cn, "SELECT SYSDATETIME()", rs -> UtilSql.fecha(rs, 1));
    }

    /** Al devolver la conexión al pool, HikariCP restaura el autoCommit. */
    private static <T> T intentar(Trabajo<T> trabajo) throws SQLException {
        try (Connection cn = ConexionBD.getInstancia().obtenerConexion()) {
            cn.setAutoCommit(false);
            try {
                T resultado = trabajo.ejecutar(cn);
                cn.commit();
                return resultado;
            } catch (SQLException | RuntimeException e) {
                deshacer(cn);
                throw e;
            }
        }
    }

    private static void deshacer(Connection cn) {
        try {
            cn.rollback();
        } catch (SQLException e) {
            // La transacción ya terminó (por ejemplo, la cerró un deadlock)
            LOG.log(Level.FINE, "Rollback: {0}", e.getMessage());
        }
    }

    private static RuntimeException traducir(SQLException e) {
        if (UtilSql.esDuplicado(e)) {
            return new ExcepcionDuplicado(e);
        }
        LOG.log(Level.SEVERE, "Error de base de datos", e);
        return new ExcepcionServicio(CodigoError.SYS_001);
    }
}
