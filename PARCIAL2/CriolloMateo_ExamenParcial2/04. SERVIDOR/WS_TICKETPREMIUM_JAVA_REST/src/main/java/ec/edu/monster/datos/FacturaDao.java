package ec.edu.monster.datos;

import ec.edu.monster.modelo.DetalleFactura;
import ec.edu.monster.modelo.Factura;
import ec.edu.monster.modelo.ReporteVentas;
import jakarta.enterprise.context.ApplicationScoped;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Facturas, sus detalles y el reporte de ventas.
 *
 * @author Mateo Criollo
 */
@ApplicationScoped
public class FacturaDao {

    private static final String CABECERA = """
            SELECT f.Numero, f.Fecha, f.Subtotal, f.Descuento, f.Iva, f.Total, f.MetodoPago, f.Estado,
                   f.PlazoMeses, f.CreditoCodigo, f.TokenQr, f.ClienteCedula, CONCAT(c.Nombre, ' ', c.Apellido)
            FROM Facturas f JOIN Clientes c ON c.Cedula = f.ClienteCedula
            """;

    /** Un boleto por guardar. */
    public record Linea(String asiento, BigDecimal precio, String ocupante) {
    }

    public void insertar(Connection cn, Factura f, List<Linea> lineas) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("""
                INSERT INTO Facturas (Numero, Fecha, Subtotal, Descuento, Iva, Total, MetodoPago, Estado, PlazoMeses,
                                      CreditoCodigo, TokenQr, ClienteCedula)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """)) {
            ps.setString(1, f.numero());
            ps.setObject(2, f.fecha());
            ps.setBigDecimal(3, f.subtotal());
            ps.setBigDecimal(4, f.descuento());
            ps.setBigDecimal(5, f.iva());
            ps.setBigDecimal(6, f.total());
            ps.setString(7, f.metodoPago());
            ps.setString(8, f.estado());
            ps.setObject(9, f.plazoMeses(), Types.INTEGER);
            ps.setObject(10, f.creditoCodigo(), Types.INTEGER);
            ps.setString(11, f.tokenQr());
            ps.setString(12, f.clienteCedula());
            ps.executeUpdate();
        }
        try (PreparedStatement ps = cn.prepareStatement("INSERT INTO DetallesFactura (FacturaNumero, AsientoCodigo, "
                + "PrecioUnitario, NombreOcupante) VALUES (?, ?, ?, ?)")) {
            for (Linea linea : lineas) {
                ps.setString(1, f.numero());
                ps.setString(2, linea.asiento());
                ps.setBigDecimal(3, linea.precio());
                ps.setString(4, linea.ocupante());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    /**
     * Cabecera de la factura; con bloquear = true, bloqueada (FOR UPDATE) para cambiar su estado.
     */
    public Optional<Factura> cabecera(Connection cn, String numero, boolean bloquear) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(CABECERA + " WHERE f.Numero = ?"
                + (bloquear ? " FOR UPDATE OF f" : ""))) {
            ps.setString(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs, List.of())) : Optional.empty();
            }
        }
    }

    /**
     * Facturas de un cliente o, con cedula null, todas; de la más reciente a la más antigua.
     */
    public List<Factura> listar(Connection cn, String cedula) throws SQLException {
        String sql = CABECERA + (cedula == null ? "" : " WHERE f.ClienteCedula = ?") + " ORDER BY f.Fecha DESC";
        List<Factura> facturas = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            if (cedula != null) {
                ps.setString(1, cedula);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    facturas.add(mapear(rs, List.of()));
                }
            }
        }
        return facturas;
    }

    public List<DetalleFactura> detalles(Connection cn, String numero) throws SQLException {
        String sql = """
                SELECT a.Codigo, p.Codigo, CONCAT(p.EquipoLocal, ' vs ', p.EquipoVisitante), p.FechaHora,
                       l.Descripcion, a.Fila, a.Numero, d.PrecioUnitario, d.NombreOcupante
                FROM DetallesFactura d JOIN Asientos a ON a.Codigo = d.AsientoCodigo
                JOIN Partidos p ON p.Codigo = a.PartidoCodigo JOIN Localidades l ON l.Codigo = a.LocalidadCodigo
                WHERE d.FacturaNumero = ? ORDER BY p.FechaHora, a.Codigo
                """;
        List<DetalleFactura> detalles = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    detalles.add(new DetalleFactura(rs.getString(1), rs.getString(2), rs.getString(3),
                            rs.getObject(4, LocalDateTime.class), rs.getString(5), rs.getString(6), rs.getInt(7),
                            rs.getBigDecimal(8), rs.getString(9)));
                }
            }
        }
        return detalles;
    }

    public void cambiarEstado(Connection cn, String numero, String estado) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("UPDATE Facturas SET Estado = ? WHERE Numero = ?")) {
            ps.setString(1, estado);
            ps.setString(2, numero);
            ps.executeUpdate();
        }
    }

    /**
     * Vendidos y recaudado por localidad, solo de facturas emitidas.
     */
    public List<ReporteVentas.Fila> ventasPorLocalidad(Connection cn, String partido) throws SQLException {
        String sql = """
                SELECT l.Descripcion, COUNT(d.Id), COALESCE(SUM(d.PrecioUnitario), 0)
                FROM Localidades l
                JOIN Partidos p ON p.EstadioCodigo = l.EstadioCodigo AND p.Codigo = ?
                LEFT JOIN Asientos a ON a.LocalidadCodigo = l.Codigo AND a.PartidoCodigo = p.Codigo
                LEFT JOIN DetallesFactura d ON d.AsientoCodigo = a.Codigo
                     AND EXISTS (SELECT 1 FROM Facturas f WHERE f.Numero = d.FacturaNumero AND f.Estado = 'EMITIDA')
                GROUP BY l.Codigo, l.Descripcion ORDER BY l.Codigo
                """;
        List<ReporteVentas.Fila> filas = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, partido);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    filas.add(new ReporteVentas.Fila(rs.getString(1), rs.getInt(2), rs.getBigDecimal(3)));
                }
            }
        }
        return filas;
    }

    private static Factura mapear(ResultSet rs, List<DetalleFactura> detalles) throws SQLException {
        return new Factura(rs.getString(1), rs.getObject(2, LocalDateTime.class), rs.getBigDecimal(3),
                rs.getBigDecimal(4), rs.getBigDecimal(5), rs.getBigDecimal(6), rs.getString(7), rs.getString(8),
                rs.getObject(9, Integer.class), rs.getObject(10, Integer.class), rs.getString(11), rs.getString(12),
                rs.getString(13), detalles);
    }
}
