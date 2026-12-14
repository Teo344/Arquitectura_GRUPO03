package ec.edu.monster.datos;

import ec.edu.monster.modelo.Cliente;
import ec.edu.monster.modelo.ReglasCredito;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Clientes y las reglas de crédito que se resuelven en SQL.
 *
 * @author Mateo Criollo
 */
@ApplicationScoped
public class ClienteDao {

    private static final String COLUMNAS
            = "SELECT Id, Cedula, Nombre, Apellido, FechaNacimiento, Genero, Estado FROM Clientes WHERE Cedula = ?";

    private static final String SQL_REGLAS = """
            SELECT EXISTS (SELECT 1 FROM Movimientos m JOIN Cuentas cu ON cu.Numero = m.CuentaNumero
                           WHERE cu.ClienteId = ? AND m.Tipo = 'DEPOSITO'
                             AND m.Fecha >= DATE_SUB(CURDATE(), INTERVAL 1 MONTH)),
                   EXISTS (SELECT 1 FROM Creditos cr WHERE cr.ClienteId = ? AND cr.Estado = 'ACTIVO')
            """;

    public Optional<Cliente> buscar(Connection cn, String cedula) throws SQLException {
        return consultar(cn, COLUMNAS, cedula);
    }

    /**
     * SELECT … FOR UPDATE: dos créditos simultáneos del mismo cliente se
     * otorgan uno detrás del otro (el segundo ya ve el crédito activo).
     */
    public Optional<Cliente> bloquear(Connection cn, String cedula) throws SQLException {
        return consultar(cn, COLUMNAS + " FOR UPDATE", cedula);
    }

    public ReglasCredito reglas(Connection cn, String clienteId) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SQL_REGLAS)) {
            ps.setString(1, clienteId);
            ps.setString(2, clienteId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return new ReglasCredito(rs.getBoolean(1), rs.getBoolean(2));
            }
        }
    }

    private static Optional<Cliente> consultar(Connection cn, String sql, String cedula) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, cedula);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Cliente(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                        rs.getDate(5).toLocalDate(), rs.getString(6), rs.getString(7)));
            }
        }
    }
}
