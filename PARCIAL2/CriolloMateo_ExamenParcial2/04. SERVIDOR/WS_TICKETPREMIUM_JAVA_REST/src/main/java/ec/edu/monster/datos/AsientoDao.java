package ec.edu.monster.datos;

import ec.edu.monster.modelo.AsientoMapa;
import ec.edu.monster.modelo.Reserva;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Asientos de TicketPremium: aquí vive la reserva temporal (RESERVADO) que la
 * Federación no conoce. Las horas de reserva se comparan siempre con NOW() de
 * la base, así no importa la zona horaria del servidor.
 *
 * @author Mateo Criollo
 */
@ApplicationScoped
public class AsientoDao {

    /** Estado de un asiento bloqueado para reservarlo o venderlo. */
    public record Bloqueado(String codigo, String partidoCodigo, String estado, String reservadoPor) {
    }

    /**
     * Devuelve a LIBRE las reservas con más de "minutos" de antigüedad.
     */
    public void liberarVencidas(Connection cn, int minutos) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("""
                UPDATE Asientos SET Estado = 'LIBRE', TimestampReserva = NULL, ReservadoPor = NULL
                WHERE Estado = 'RESERVADO' AND TimestampReserva < NOW() - INTERVAL ? MINUTE
                """)) {
            ps.setInt(1, minutos);
            ps.executeUpdate();
        }
    }

    /**
     * Bloquea (FOR UPDATE) los asientos indicados; los que no existen no vuelven.
     */
    public List<Bloqueado> bloquear(Connection cn, List<String> codigos) throws SQLException {
        String sql = "SELECT Codigo, PartidoCodigo, Estado, ReservadoPor FROM Asientos WHERE Codigo IN ("
                + marcas(codigos.size()) + ") ORDER BY Codigo FOR UPDATE";
        List<Bloqueado> asientos = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            asignar(ps, codigos, 1);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    asientos.add(new Bloqueado(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4)));
                }
            }
        }
        return asientos;
    }

    /**
     * Reserva (o renueva la reserva de) los asientos para el cliente, desde ahora.
     */
    public void reservar(Connection cn, List<String> codigos, String cedula) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("UPDATE Asientos SET Estado = 'RESERVADO', "
                + "TimestampReserva = NOW(), ReservadoPor = ? WHERE Codigo IN (" + marcas(codigos.size()) + ")")) {
            ps.setString(1, cedula);
            asignar(ps, codigos, 2);
            ps.executeUpdate();
        }
    }

    public void vender(Connection cn, List<String> codigos) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("UPDATE Asientos SET Estado = 'VENDIDO', "
                + "TimestampReserva = NULL WHERE Codigo IN (" + marcas(codigos.size()) + ")")) {
            asignar(ps, codigos, 1);
            ps.executeUpdate();
        }
    }

    /**
     * Libera los asientos que sigan reservados por el cliente; devuelve cuántos.
     */
    public int liberar(Connection cn, List<String> codigos, String cedula) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("UPDATE Asientos SET Estado = 'LIBRE', "
                + "TimestampReserva = NULL, ReservadoPor = NULL WHERE Estado = 'RESERVADO' AND ReservadoPor = ? "
                + "AND Codigo IN (" + marcas(codigos.size()) + ")")) {
            ps.setString(1, cedula);
            asignar(ps, codigos, 2);
            return ps.executeUpdate();
        }
    }

    public List<Reserva> reservasDe(Connection cn, String cedula, int minutos) throws SQLException {
        String sql = """
                SELECT a.Codigo, p.Codigo, CONCAT(p.EquipoLocal, ' vs ', p.EquipoVisitante), p.FechaHora,
                       l.Descripcion, a.Fila, a.Numero,
                       GREATEST(0, TIMESTAMPDIFF(SECOND, NOW(), a.TimestampReserva + INTERVAL ? MINUTE))
                FROM Asientos a JOIN Partidos p ON p.Codigo = a.PartidoCodigo
                JOIN Localidades l ON l.Codigo = a.LocalidadCodigo
                WHERE a.Estado = 'RESERVADO' AND a.ReservadoPor = ?
                ORDER BY p.FechaHora, a.Codigo
                """;
        List<Reserva> reservas = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, minutos);
            ps.setString(2, cedula);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reservas.add(new Reserva(rs.getString(1), rs.getString(2), rs.getString(3),
                            rs.getObject(4, LocalDateTime.class), rs.getString(5), rs.getString(6), rs.getInt(7),
                            rs.getLong(8)));
                }
            }
        }
        return reservas;
    }

    /**
     * Asientos del partido con su estado y, si están vendidos, la factura
     * emitida, el cliente y el ocupante.
     */
    public List<AsientoMapa> mapa(Connection cn, String partido, String cedula, boolean admin) throws SQLException {
        String sql = """
                SELECT a.Codigo, a.LocalidadCodigo, l.Descripcion, a.Fila, a.Numero, a.Estado, a.ReservadoPor,
                       f.Numero, CONCAT(c.Nombre, ' ', c.Apellido), d.NombreOcupante
                FROM Asientos a JOIN Localidades l ON l.Codigo = a.LocalidadCodigo
                LEFT JOIN DetallesFactura d ON d.AsientoCodigo = a.Codigo AND a.Estado = 'VENDIDO'
                     AND EXISTS (SELECT 1 FROM Facturas x WHERE x.Numero = d.FacturaNumero AND x.Estado = 'EMITIDA')
                LEFT JOIN Facturas f ON f.Numero = d.FacturaNumero
                LEFT JOIN Clientes c ON c.Cedula = f.ClienteCedula
                WHERE a.PartidoCodigo = ?
                ORDER BY a.LocalidadCodigo, a.Fila, a.Numero
                """;
        List<AsientoMapa> asientos = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, partido);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    boolean propio = cedula.equals(rs.getString(7));
                    asientos.add(new AsientoMapa(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                            rs.getInt(5), rs.getString(6), propio, admin ? rs.getString(8) : null,
                            admin ? rs.getString(9) : null, admin ? rs.getString(10) : null));
                }
            }
        }
        return asientos;
    }

    private static String marcas(int n) {
        return String.join(",", Collections.nCopies(n, "?"));
    }

    private static void asignar(PreparedStatement ps, List<String> valores, int desde) throws SQLException {
        for (int i = 0; i < valores.size(); i++) {
            ps.setString(desde + i, valores.get(i));
        }
    }
}
