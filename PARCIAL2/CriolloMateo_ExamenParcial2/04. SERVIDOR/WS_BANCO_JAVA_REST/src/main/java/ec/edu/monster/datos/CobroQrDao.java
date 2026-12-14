package ec.edu.monster.datos;

import ec.edu.monster.modelo.CobroQr;
import jakarta.enterprise.context.ApplicationScoped;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Cobros con QR y establecimientos.
 *
 * @author Mateo Criollo
 */
@ApplicationScoped
public class CobroQrDao {

    private static final String COLUMNAS = """
            SELECT q.Token, q.EstablecimientoCodigo, e.Nombre, q.Referencia, q.Monto, q.Estado, q.FechaCreacion,
                   q.FechaExpiracion, q.CuentaOrigen, q.FechaPago, q.ClaveIdempotencia
            FROM CobrosQr q JOIN Establecimientos e ON e.Codigo = q.EstablecimientoCodigo
            """;

    /**
     * Cobro con la clave de idempotencia con que se pagó (null si no se pagó).
     */
    public record Fila(CobroQr cobro, String claveIdempotencia) {
    }

    public Optional<String> cuentaEstablecimiento(Connection cn, String codigo) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("SELECT CuentaNumero FROM Establecimientos WHERE Codigo = ?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(rs.getString(1)) : Optional.empty();
            }
        }
    }

    public Optional<Fila> buscar(Connection cn, String token, boolean bloquear) throws SQLException {
        return consultar(cn, COLUMNAS + "WHERE q.Token = ?" + (bloquear ? " FOR UPDATE" : ""), token, null);
    }

    public Optional<Fila> porReferencia(Connection cn, String establecimiento, String referencia) throws SQLException {
        return consultar(cn, COLUMNAS + "WHERE q.EstablecimientoCodigo = ? AND q.Referencia = ? FOR UPDATE",
                establecimiento, referencia);
    }

    public void insertar(Connection cn, String token, String establecimiento, String referencia, BigDecimal monto,
            LocalDateTime expira) throws SQLException {
        String sql = """
                INSERT INTO CobrosQr (Token, EstablecimientoCodigo, Referencia, Monto, FechaExpiracion)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, token);
            ps.setString(2, establecimiento);
            ps.setString(3, referencia);
            ps.setBigDecimal(4, monto);
            ps.setTimestamp(5, Timestamp.valueOf(expira));
            ps.executeUpdate();
        }
    }

    public void marcarPagado(Connection cn, String token, String cuenta, int movDebito, int movCredito,
            String claveIdempotencia) throws SQLException {
        String sql = """
                UPDATE CobrosQr SET Estado = 'PAGADO', CuentaOrigen = ?, MovDebito = ?, MovCredito = ?,
                       ClaveIdempotencia = ?, FechaPago = NOW()
                WHERE Token = ?
                """;
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, cuenta);
            ps.setInt(2, movDebito);
            ps.setInt(3, movCredito);
            ps.setString(4, claveIdempotencia);
            ps.setString(5, token);
            ps.executeUpdate();
        }
    }

    /**
     * Un cobro vencido se reemplaza por uno nuevo para la misma referencia.
     */
    public void renovar(Connection cn, String tokenViejo, String tokenNuevo, BigDecimal monto, LocalDateTime expira)
            throws SQLException {
        String sql = """
                UPDATE CobrosQr SET Token = ?, Monto = ?, Estado = 'PENDIENTE', FechaCreacion = NOW(),
                       FechaExpiracion = ? WHERE Token = ? AND Estado <> 'PAGADO'
                """;
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, tokenNuevo);
            ps.setBigDecimal(2, monto);
            ps.setTimestamp(3, Timestamp.valueOf(expira));
            ps.setString(4, tokenViejo);
            ps.executeUpdate();
        }
    }

    public void marcarExpirado(Connection cn, String token) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "UPDATE CobrosQr SET Estado = 'EXPIRADO' WHERE Token = ? AND Estado = 'PENDIENTE'")) {
            ps.setString(1, token);
            ps.executeUpdate();
        }
    }

    private static Optional<Fila> consultar(Connection cn, String sql, String p1, String p2) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, p1);
            if (p2 != null) {
                ps.setString(2, p2);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Timestamp pago = rs.getTimestamp(10);
                return Optional.of(new Fila(new CobroQr(rs.getString(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getBigDecimal(5), rs.getString(6), rs.getTimestamp(7).toLocalDateTime(),
                        rs.getTimestamp(8).toLocalDateTime(), rs.getString(9),
                        pago == null ? null : pago.toLocalDateTime()), rs.getString(11)));
            }
        }
    }
}
