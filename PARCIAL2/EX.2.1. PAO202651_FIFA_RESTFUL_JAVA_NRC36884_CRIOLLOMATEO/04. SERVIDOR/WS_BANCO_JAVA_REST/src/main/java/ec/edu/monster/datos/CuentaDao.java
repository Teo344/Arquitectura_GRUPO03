package ec.edu.monster.datos;

import ec.edu.monster.modelo.Cuenta;
import jakarta.enterprise.context.ApplicationScoped;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Cuentas de los clientes y del establecimiento.
 *
 * @author Mateo Criollo
 */
@ApplicationScoped
public class CuentaDao {

    public List<Cuenta> deCliente(Connection cn, String cedula) throws SQLException {
        String sql = """
                SELECT cu.Numero, cu.Tipo, cu.Saldo FROM Cuentas cu JOIN Clientes c ON c.Id = cu.ClienteId
                WHERE c.Cedula = ? ORDER BY cu.Numero
                """;
        List<Cuenta> cuentas = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, cedula);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cuentas.add(new Cuenta(rs.getString(1), rs.getString(2), rs.getBigDecimal(3)));
                }
            }
        }
        return cuentas;
    }

    /**
     * Bloquea la cuenta (FOR UPDATE) y devuelve el saldo; vacío si la cuenta
     * no existe o no es del cliente indicado.
     */
    public Optional<BigDecimal> bloquearSaldo(Connection cn, String numero, String cedula) throws SQLException {
        String sql = """
                SELECT cu.Saldo FROM Cuentas cu JOIN Clientes c ON c.Id = cu.ClienteId
                WHERE cu.Numero = ? AND c.Cedula = ? AND c.Estado = 'ACTIVO' FOR UPDATE
                """;
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, numero);
            ps.setString(2, cedula);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(rs.getBigDecimal(1)) : Optional.empty();
            }
        }
    }

    public void bloquear(Connection cn, String numero) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("SELECT Saldo FROM Cuentas WHERE Numero = ? FOR UPDATE")) {
            ps.setString(1, numero);
            ps.executeQuery().close();
        }
    }

    /**
     * Suma (positivo) o resta (negativo) al saldo. El CHECK Saldo >= 0 de la
     * tabla es la última defensa si alguien se salta la validación.
     */
    public void moverSaldo(Connection cn, String numero, BigDecimal delta) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("UPDATE Cuentas SET Saldo = Saldo + ? WHERE Numero = ?")) {
            ps.setBigDecimal(1, delta);
            ps.setString(2, numero);
            ps.executeUpdate();
        }
    }
}
