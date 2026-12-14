package ec.edu.monster.datos;

import jakarta.enterprise.context.ApplicationScoped;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Promedios de depósitos y retiros (monto máximo) y registro de movimientos.
 *
 * @author Mateo Criollo
 */
@ApplicationScoped
public class MovimientoDao {

    public record Promedios(BigDecimal depositos, BigDecimal retiros) {
    }

    /**
     * Promedio por transacción de todas las cuentas del cliente en la ventana;
     * sin movimientos de un tipo, su promedio es 0.
     */
    private static final String SQL_PROMEDIOS = """
            SELECT COALESCE(AVG(CASE WHEN m.Tipo = 'DEPOSITO' THEN m.Monto END), 0),
                   COALESCE(AVG(CASE WHEN m.Tipo = 'RETIRO' THEN m.Monto END), 0)
            FROM Cuentas cu JOIN Movimientos m ON m.CuentaNumero = cu.Numero
            WHERE cu.ClienteId = ? AND m.Fecha >= DATE_SUB(CURDATE(), INTERVAL ? MONTH)
            """;

    private static final String SQL_INSERTAR
            = "INSERT INTO Movimientos (CuentaNumero, Tipo, Monto, Fecha) VALUES (?, ?, ?, NOW())";

    public Promedios promedios(Connection cn, String clienteId, int meses) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SQL_PROMEDIOS)) {
            ps.setString(1, clienteId);
            ps.setInt(2, meses);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return new Promedios(rs.getBigDecimal(1), rs.getBigDecimal(2));
            }
        }
    }

    public int insertar(Connection cn, String cuenta, String tipo, BigDecimal monto) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cuenta);
            ps.setString(2, tipo);
            ps.setBigDecimal(3, monto);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
