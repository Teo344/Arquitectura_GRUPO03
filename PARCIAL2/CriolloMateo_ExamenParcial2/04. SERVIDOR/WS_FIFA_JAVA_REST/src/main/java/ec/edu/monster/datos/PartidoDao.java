package ec.edu.monster.datos;

import ec.edu.monster.modelo.Partido;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Partidos de fútbol (PartidosFutbol).
 *
 * @author Mateo Criollo
 */
@ApplicationScoped
public class PartidoDao {

    private static final String COLUMNAS = "SELECT Codigo, EquipoLocal, EquipoVisitante, FechaHora, EstadioCodigo "
            + "FROM PartidosFutbol ";

    public List<Partido> desde(Connection cn, LocalDateTime desde) throws SQLException {
        List<Partido> partidos = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement(COLUMNAS + "WHERE FechaHora >= ? ORDER BY FechaHora, Codigo")) {
            ps.setObject(1, desde);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    partidos.add(mapear(rs));
                }
            }
        }
        return partidos;
    }

    public boolean existe(Connection cn, String codigo) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("SELECT 1 FROM PartidosFutbol WHERE Codigo = ?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static Partido mapear(ResultSet rs) throws SQLException {
        return new Partido(rs.getString(1), rs.getString(2), rs.getString(3),
                rs.getObject(4, LocalDateTime.class), rs.getString(5));
    }
}
