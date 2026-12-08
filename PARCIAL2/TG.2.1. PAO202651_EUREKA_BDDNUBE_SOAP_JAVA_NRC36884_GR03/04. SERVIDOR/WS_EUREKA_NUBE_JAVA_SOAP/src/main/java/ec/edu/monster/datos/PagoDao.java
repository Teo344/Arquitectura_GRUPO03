package ec.edu.monster.datos;

import ec.edu.monster.modelo.Pago;
import jakarta.enterprise.context.ApplicationScoped;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Pagos con QR (tabla pagos, script 06): idempotencia, comprobante, historial y cobros.
 *
 * @author carlo
 */
@ApplicationScoped
public class PagoDao {

    private static final String SELECT = """
            SELECT p.id_pago, p.referencia, p.codigo_cliente,
                   CONCAT(c.vch_clienombre, ' ', c.vch_cliepaterno, ' ', c.vch_cliematerno),
                   p.cuenta_origen, p.id_establecimiento, e.nombre, e.cuenta_receptora, p.id_qr, q.token,
                   p.importe, p.moneda, p.estado, p.clave_idempotencia, p.mov_debito, p.mov_credito,
                   p.fecha_pago
            FROM pagos p
            JOIN cliente c ON c.chr_cliecodigo = p.codigo_cliente
            JOIN establecimientos e ON e.id_establecimiento = p.id_establecimiento
            JOIN codigos_qr q ON q.id_qr = p.id_qr
            """;

    private static final String ORDEN = " ORDER BY p.fecha_pago DESC, p.id_pago DESC";

    public Optional<Pago> buscarPorClave(Connection cn, String clave) throws SQLException {
        return uno(cn, SELECT + " WHERE p.clave_idempotencia = ?", clave);
    }

    public Optional<Pago> buscarPorReferencia(Connection cn, String referencia) throws SQLException {
        return uno(cn, SELECT + " WHERE p.referencia = ?", referencia);
    }

    /** Pagos hechos por el cliente (historial, RF-18). */
    public List<Pago> listarDeCliente(Connection cn, String codigoCliente) throws SQLException {
        return varios(cn, SELECT + " WHERE p.codigo_cliente = ?" + ORDEN, codigoCliente);
    }

    /** Pagos recibidos por los comercios del cliente dueño (RF-19). */
    public List<Pago> listarRecibidosPor(Connection cn, String codigoClienteDuenio) throws SQLException {
        return varios(cn, SELECT + """
                 JOIN cuenta cr ON cr.chr_cuencodigo = e.cuenta_receptora
                 WHERE cr.chr_cliecodigo = ?""" + ORDEN, codigoClienteDuenio);
    }

    /** Pagos recibidos por todos los comercios (cajero, RF-19). */
    public List<Pago> listarTodos(Connection cn) throws SQLException {
        return varios(cn, SELECT + ORDEN, null);
    }

    public boolean existeReferencia(Connection cn, String referencia) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("SELECT COUNT(*) FROM pagos WHERE referencia = ?")) {
            ps.setString(1, referencia);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /** Inserta el pago COMPLETADO (dentro de la transacción del pago). */
    public void insertar(Connection cn, String referencia, String codigoCliente, String cuentaOrigen,
            long idEstablecimiento, long idQr, BigDecimal importe, String moneda, String clave,
            int movDebito, int movCredito) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("""
                INSERT INTO pagos (referencia, codigo_cliente, cuenta_origen, id_establecimiento, id_qr,
                                   importe, moneda, estado, clave_idempotencia, mov_debito, mov_credito,
                                   fecha_pago)
                VALUES (?, ?, ?, ?, ?, ?, ?, 'COMPLETADO', ?, ?, ?, ?)""")) {
            ps.setString(1, referencia);
            ps.setString(2, codigoCliente);
            ps.setString(3, cuentaOrigen);
            ps.setLong(4, idEstablecimiento);
            ps.setLong(5, idQr);
            ps.setBigDecimal(6, importe);
            ps.setString(7, moneda);
            ps.setString(8, clave);
            ps.setInt(9, movDebito);
            ps.setInt(10, movCredito);
            ps.setTimestamp(11, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
        }
    }

    private static Optional<Pago> uno(Connection cn, String sql, String parametro) throws SQLException {
        List<Pago> lista = varios(cn, sql, parametro);
        return lista.isEmpty() ? Optional.empty() : Optional.of(lista.get(0));
    }

    private static List<Pago> varios(Connection cn, String sql, String parametro) throws SQLException {
        List<Pago> pagos = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            if (parametro != null) {
                ps.setString(1, parametro);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp fecha = rs.getTimestamp(17);
                    pagos.add(new Pago(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getString(4),
                            rs.getString(5), rs.getLong(6), rs.getString(7), rs.getString(8), rs.getLong(9),
                            rs.getString(10), rs.getBigDecimal(11), rs.getString(12), rs.getString(13),
                            rs.getString(14), (Integer) rs.getObject(15, Integer.class),
                            (Integer) rs.getObject(16, Integer.class), fecha == null ? null : fecha.toLocalDateTime()));
                }
            }
        }
        return pagos;
    }
}
