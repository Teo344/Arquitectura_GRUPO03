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
 * Acceso a la tabla cuenta: consulta (RQF-003), cuentas de un cliente (RF-08), dueño de la cuenta
 * (banca en línea) y bloqueo y actualización de saldo dentro de una transacción (RN-07).
 *
 * @author carlo
 */
@ApplicationScoped
public class CuentaDao {

    private static final String SELECT_DETALLE = """
            SELECT c.chr_cuencodigo,
                   CONCAT(cl.vch_clienombre, ' ', cl.vch_cliepaterno, ' ', cl.vch_cliematerno),
                   c.chr_monecodigo, m.vch_monedescripcion, c.dec_cuensaldo, c.vch_cuenestado,
                   s.vch_sucunombre, c.dtt_cuenfechacreacion, c.int_cuencontmov, c.chr_cliecodigo
            FROM cuenta c
            JOIN cliente  cl ON cl.chr_cliecodigo = c.chr_cliecodigo
            JOIN moneda   m  ON m.chr_monecodigo  = c.chr_monecodigo
            JOIN sucursal s  ON s.chr_sucucodigo  = c.chr_sucucodigo
            """;

    private static final String SQL_BUSCAR = SELECT_DETALLE + " WHERE c.chr_cuencodigo = ?";

    private static final String SQL_LISTAR_CLIENTE = SELECT_DETALLE
            + " WHERE c.chr_cliecodigo = ? ORDER BY c.chr_cuencodigo";

    private static final String SQL_BLOQUEAR = """
            SELECT chr_cuencodigo, chr_monecodigo, dec_cuensaldo, vch_cuenestado, int_cuencontmov,
                   chr_cliecodigo
            FROM cuenta
            WHERE chr_cuencodigo = ?
            FOR UPDATE
            """;

    private static final String SQL_ES_DEL_CLIENTE = """
            SELECT COUNT(*) FROM cuenta WHERE chr_cuencodigo = ? AND chr_cliecodigo = ?
            """;

    private static final String SQL_ACTUALIZAR = """
            UPDATE cuenta SET dec_cuensaldo = ?, int_cuencontmov = ?
            WHERE chr_cuencodigo = ?
            """;

    public Optional<Cuenta> buscar(Connection cn, String codigo) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SQL_BUSCAR)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(detalle(rs)) : Optional.empty();
            }
        }
    }

    /** Todas las cuentas del cliente (también las canceladas), ordenadas por código. */
    public List<Cuenta> listarPorCliente(Connection cn, String codigoCliente) throws SQLException {
        List<Cuenta> cuentas = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement(SQL_LISTAR_CLIENTE)) {
            ps.setString(1, codigoCliente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cuentas.add(detalle(rs));
                }
            }
        }
        return cuentas;
    }

    /** ¿La cuenta existe y su titular es el cliente? */
    public boolean perteneceA(Connection cn, String codigoCuenta, String codigoCliente) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SQL_ES_DEL_CLIENTE)) {
            ps.setString(1, codigoCuenta);
            ps.setString(2, codigoCliente);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /**
     * SELECT … FOR UPDATE: la fila queda bloqueada hasta el commit o rollback
     * de la conexión, que debe tener autoCommit desactivado.
     */
    public Optional<Cuenta> bloquear(Connection cn, String codigo) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SQL_BLOQUEAR)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Cuenta(rs.getString(1), null, rs.getString(2), null,
                        rs.getBigDecimal(3), rs.getString(4), null, null, rs.getInt(5), rs.getString(6)));
            }
        }
    }

    public void actualizar(Connection cn, String codigo, BigDecimal saldo, int contador) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setBigDecimal(1, saldo);
            ps.setInt(2, contador);
            ps.setString(3, codigo);
            ps.executeUpdate();
        }
    }

    private static Cuenta detalle(ResultSet rs) throws SQLException {
        return new Cuenta(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                rs.getBigDecimal(5), rs.getString(6), rs.getString(7), rs.getDate(8).toLocalDate(),
                rs.getInt(9), rs.getString(10));
    }
}
