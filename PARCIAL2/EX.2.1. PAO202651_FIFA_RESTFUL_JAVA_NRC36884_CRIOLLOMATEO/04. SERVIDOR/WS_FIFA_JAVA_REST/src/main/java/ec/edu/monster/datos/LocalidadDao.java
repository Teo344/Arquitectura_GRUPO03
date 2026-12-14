package ec.edu.monster.datos;

import ec.edu.monster.modelo.Localidad;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;

/**
 * Localidades por partido (LocalidadesPartido).
 *
 * @author Mateo Criollo
 */
@ApplicationScoped
public class LocalidadDao {

    public List<Localidad> conDisponibilidad(Connection cn, String partido) throws SQLException {
        String sql = """
                SELECT Codigo, Descripcion, PartidoCodigo, Capacidad, Disponibilidad, PrecioBase
                FROM LocalidadesPartido WHERE PartidoCodigo = ? AND Disponibilidad > 0 ORDER BY Codigo
                """;
        List<Localidad> localidades = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, partido);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    localidades.add(new Localidad(rs.getString(1), rs.getString(2), rs.getString(3), rs.getInt(4),
                            rs.getInt(5), rs.getBigDecimal(6)));
                }
            }
        }
        return localidades;
    }

    /**
     * Bloquea la localidad (FOR UPDATE) y devuelve su disponibilidad; vacío si
     * no existe. Dos ventas a la vez de la misma localidad se ejecutan en fila.
     */
    public OptionalInt bloquearDisponibilidad(Connection cn, String codigo) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT Disponibilidad FROM LocalidadesPartido WHERE Codigo = ? FOR UPDATE")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? OptionalInt.of(rs.getInt(1)) : OptionalInt.empty();
            }
        }
    }

    public void decrementar(Connection cn, String codigo, int cantidad) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "UPDATE LocalidadesPartido SET Disponibilidad = Disponibilidad - ? WHERE Codigo = ?")) {
            ps.setInt(1, cantidad);
            ps.setString(2, codigo);
            ps.executeUpdate();
        }
    }
}
