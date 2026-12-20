package ec.edu.monster.datos;

import static ec.edu.monster.datos.UtilSql.recortar;

import ec.edu.monster.modelo.Cliente;
import ec.edu.monster.modelo.DatosReglas;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Clientes y los datos de las reglas de crédito. Las fechas ("último mes", "últimos 3 meses", la
 * edad) se calculan con el reloj de la base, no con el del servidor de aplicaciones.
 *
 * @author carlo
 */
public class ClienteDao {

    private static final String CONSULTA = "SELECT Id, Cedula, Nombre, Apellido, Genero, Estado FROM Clientes ";

    private static final String MOVIMIENTOS = "FROM Movimientos m JOIN Cuentas c ON c.Numero = m.CuentaNumero "
            + "WHERE c.ClienteId = cl.Id AND m.Tipo = '%s' AND m.Fecha >= NOW(6) - INTERVAL %d MONTH";

    private static final String REGLAS = "SELECT "
            + "CASE WHEN EXISTS (SELECT 1 " + MOVIMIENTOS.formatted("DEP", 1) + ") THEN 1 ELSE 0 END, "
            + "TIMESTAMPDIFF(YEAR, cl.FechaNacimiento, NOW(6)), "
            + "CASE WHEN EXISTS (SELECT 1 FROM Creditos cr WHERE cr.ClienteId = cl.Id AND cr.Estado = 'ACTIVO') THEN 1 ELSE 0 END, "
            + "COALESCE((SELECT AVG(m.Monto) " + MOVIMIENTOS.formatted("DEP", 3) + "), 0), "
            + "COALESCE((SELECT AVG(m.Monto) " + MOVIMIENTOS.formatted("RET", 3) + "), 0) "
            + "FROM Clientes cl WHERE cl.Id = ?";

    public Cliente buscarPorCedula(Connection cn, String cedula) throws SQLException {
        return buscar(cn, CONSULTA + "WHERE Cedula = ?", cedula);
    }

    /** Igual, pero la fila queda bloqueada hasta el fin de la transacción. */
    public Cliente buscarBloqueando(Connection cn, String cedula) throws SQLException {
        return buscar(cn, CONSULTA + "WHERE Cedula = ? FOR UPDATE", cedula);
    }

    public DatosReglas reglas(Connection cn, Cliente cliente) throws SQLException {
        return UtilSql.uno(cn, REGLAS, rs -> new DatosReglas(rs.getInt(1) == 1, rs.getInt(2), rs.getInt(3) == 1,
                rs.getBigDecimal(4), rs.getBigDecimal(5)), cliente.id());
    }

    private static Cliente buscar(Connection cn, String sql, String cedula) throws SQLException {
        return UtilSql.uno(cn, sql, rs -> new Cliente(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                rs.getString(5), rs.getString(6)), recortar(cedula, 50));
    }
}
