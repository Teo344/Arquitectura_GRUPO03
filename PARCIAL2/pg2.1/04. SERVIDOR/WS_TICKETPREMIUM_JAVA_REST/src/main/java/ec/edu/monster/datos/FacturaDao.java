package ec.edu.monster.datos;

import ec.edu.monster.modelo.DetalleFactura;
import ec.edu.monster.modelo.Factura;
import ec.edu.monster.modelo.Partido;
import ec.edu.monster.modelo.Totales;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Facturas y DetallesFactura.
 *
 * @author carlo
 */
public class FacturaDao {

    private static final String CONSULTA = "SELECT f.Numero, f.Fecha, f.Subtotal, f.Descuento, f.Iva, f.Total, f.MetodoPago, "
            + "f.ClienteCedula, CONCAT(c.Nombre, ' ', c.Apellido), f.Estado, f.CreditoCodigo, f.PlazoMeses, f.TokenQr, f.VenceQr, "
            + "f.VendedorCedula FROM Facturas f JOIN Clientes c ON c.Cedula = f.ClienteCedula ";

    public void insertar(Connection cn, Factura f) throws SQLException {
        Totales t = f.totales();
        UtilSql.ejecutar(cn, "INSERT INTO Facturas (Numero, Fecha, Subtotal, Descuento, Iva, Total, MetodoPago, "
                + "ClienteCedula, Estado, CreditoCodigo, PlazoMeses, TokenQr, VenceQr, VendedorCedula) "
                + "VALUES (?, NOW(6), ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)", f.numero(), t.subtotal(), t.descuento(), t.iva(), t.total(),
                f.metodoPago(), f.clienteCedula(), f.estado(), f.creditoCodigo(), f.plazoMeses(), f.tokenQr(), f.venceQr(), f.vendedorCedula());
    }

    public void insertarDetalle(Connection cn, String factura, DetalleFactura d) throws SQLException {
        UtilSql.ejecutar(cn, "INSERT INTO DetallesFactura (FacturaNumero, AsientoCodigo, PrecioUnitario, OcupanteNombre, "
                + "OcupanteCedula) VALUES (?, ?, ?, ?, ?)", factura, d.asientoCodigo(), d.precioUnitario(), d.ocupanteNombre(), d.ocupanteCedula());
    }

    /** La factura con su detalle, o null. */
    public Factura buscar(Connection cn, String numero) throws SQLException {
        Factura factura = UtilSql.uno(cn, CONSULTA + "WHERE f.Numero = ?", FacturaDao::leer, numero);
        return factura == null ? null : factura.conDetalles(detalles(cn, numero));
    }

    public Factura buscarPorToken(Connection cn, String token) throws SQLException {
        return UtilSql.uno(cn, CONSULTA + "WHERE f.TokenQr = ?", FacturaDao::leer, token);
    }

    /** Las de un cliente, o todas si la cédula es null. Sin el detalle. */
    public List<Factura> listar(Connection cn, String cedula) throws SQLException {
        return UtilSql.lista(cn, CONSULTA + "WHERE (? IS NULL OR f.ClienteCedula = ?) ORDER BY f.Fecha DESC, f.Numero DESC",
                FacturaDao::leer, cedula, cedula);
    }

    public List<String> pendientesQr(Connection cn) throws SQLException {
        return UtilSql.lista(cn, "SELECT Numero FROM Facturas WHERE Estado = 'PENDIENTE_QR' ORDER BY Fecha", rs -> rs.getString(1));
    }

    /** Pasa de PENDIENTE_QR a otro estado; false si otra petición ya lo hizo. */
    public boolean resolver(Connection cn, String numero, String estado) throws SQLException {
        return UtilSql.ejecutar(cn, "UPDATE Facturas SET Estado = ? WHERE Numero = ? AND Estado = 'PENDIENTE_QR'", estado, numero) == 1;
    }

    /** Partidos de esa fecha y hora en los que la persona ya ocupa un asiento (facturas no anuladas). */
    public List<Partido> partidosDelOcupante(Connection cn, String cedula, LocalDateTime fechaHora) throws SQLException {
        return UtilSql.lista(cn, "SELECT DISTINCT p.Codigo, p.EquipoLocal, p.EquipoVisitante, p.FechaHora, p.EstadioCodigo, "
                + "e.Nombre, e.Ciudad FROM DetallesFactura d JOIN Facturas f ON f.Numero = d.FacturaNumero "
                + "JOIN Asientos a ON a.Codigo = d.AsientoCodigo JOIN Partidos p ON p.Codigo = a.PartidoCodigo "
                + "JOIN Estadios e ON e.Codigo = p.EstadioCodigo "
                + "WHERE d.OcupanteCedula = ? AND p.FechaHora = ? AND f.Estado <> 'ANULADA' ORDER BY p.Codigo",
                rs -> new Partido(rs.getString(1), rs.getString(2), rs.getString(3), UtilSql.fecha(rs, 4), rs.getString(5), rs.getString(6),
                        rs.getString(7)), cedula, fechaHora);
    }

    /** Cédulas con asiento en el partido que a esa otra fecha y hora ya ocupan uno en un partido distinto. */
    public List<String> ocupantesEnConflicto(Connection cn, String partido, LocalDateTime fechaHora) throws SQLException {
        return UtilSql.lista(cn, "SELECT DISTINCT d.OcupanteCedula FROM DetallesFactura d JOIN Facturas f ON f.Numero = d.FacturaNumero "
                + "JOIN Asientos a ON a.Codigo = d.AsientoCodigo WHERE a.PartidoCodigo = ? AND f.Estado <> 'ANULADA' "
                + "AND EXISTS (SELECT 1 FROM DetallesFactura d2 JOIN Facturas f2 ON f2.Numero = d2.FacturaNumero "
                + "JOIN Asientos a2 ON a2.Codigo = d2.AsientoCodigo JOIN Partidos p2 ON p2.Codigo = a2.PartidoCodigo "
                + "WHERE d2.OcupanteCedula = d.OcupanteCedula AND f2.Estado <> 'ANULADA' AND p2.Codigo <> ? AND p2.FechaHora = ?) "
                + "ORDER BY d.OcupanteCedula", rs -> rs.getString(1), partido, partido, fechaHora);
    }

    /**
     * Bloqueo por cédula hasta el fin de la transacción (la fila de BloqueosOcupante); si otra compra
     * la retiene más de 10 s (innodb_lock_wait_timeout en db.url), falla.
     */
    public void bloquearOcupante(Connection cn, String cedula) throws SQLException {
        UtilSql.ejecutar(cn, "INSERT INTO BloqueosOcupante (Cedula) VALUES (?) ON DUPLICATE KEY UPDATE Cedula = Cedula", cedula);
    }

    private static List<DetalleFactura> detalles(Connection cn, String numero) throws SQLException {
        return UtilSql.lista(cn, "SELECT d.AsientoCodigo, a.LocalidadCodigo, a.Fila, a.Numero, a.PartidoCodigo, "
                + "CONCAT(p.EquipoLocal, ' vs ', p.EquipoVisitante), p.FechaHora, e.Nombre, l.Descripcion, d.PrecioUnitario, "
                + "d.OcupanteNombre, d.OcupanteCedula FROM DetallesFactura d JOIN Asientos a ON a.Codigo = d.AsientoCodigo "
                + "JOIN Localidades l ON l.Codigo = a.LocalidadCodigo JOIN Partidos p ON p.Codigo = a.PartidoCodigo "
                + "JOIN Estadios e ON e.Codigo = p.EstadioCodigo WHERE d.FacturaNumero = ? ORDER BY p.FechaHora, d.AsientoCodigo",
                rs -> new DetalleFactura(rs.getString(1), rs.getString(2), rs.getString(3), rs.getInt(4), rs.getString(5), rs.getString(6),
                        UtilSql.fecha(rs, 7), rs.getString(8), rs.getString(9), rs.getBigDecimal(10), rs.getString(11), rs.getString(12)), numero);
    }

    private static Factura leer(ResultSet rs) throws SQLException {
        return new Factura(rs.getString(1), UtilSql.fecha(rs, 2),
                new Totales(rs.getBigDecimal(3), rs.getBigDecimal(4), rs.getBigDecimal(5), rs.getBigDecimal(6)), rs.getString(7), rs.getString(8),
                rs.getString(9), rs.getString(10), UtilSql.enteroONull(rs, 11), UtilSql.enteroONull(rs, 12), rs.getString(13),
                UtilSql.fecha(rs, 14), rs.getString(15), List.of());
    }
}
