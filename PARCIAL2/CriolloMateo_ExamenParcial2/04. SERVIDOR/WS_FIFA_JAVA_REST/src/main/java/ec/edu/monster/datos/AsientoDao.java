package ec.edu.monster.datos;

import ec.edu.monster.modelo.Asiento;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Asientos de cada localidad.
 *
 * @author Mateo Criollo
 */
@ApplicationScoped
public class AsientoDao {

    public List<Asiento> dePartido(Connection cn, String partido) throws SQLException {
        String sql = """
                SELECT a.CodigoAsiento, a.Fila, a.Numero, a.Estado, a.LocalidadPartidoCodigo
                FROM Asientos a JOIN LocalidadesPartido lp ON lp.Codigo = a.LocalidadPartidoCodigo
                WHERE lp.PartidoCodigo = ? ORDER BY lp.Codigo, a.Fila, a.Numero
                """;
        List<Asiento> asientos = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, partido);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    asientos.add(new Asiento(rs.getString(1), rs.getString(2), rs.getInt(3), rs.getString(4),
                            rs.getString(5)));
                }
            }
        }
        return asientos;
    }

    /**
     * Bloquea (FOR UPDATE) los asientos indicados que pertenecen a la
     * localidad y devuelve sus estados.
     */
    public List<String> bloquearEstados(Connection cn, String localidad, List<String> codigos) throws SQLException {
        String sql = "SELECT Estado FROM Asientos WHERE LocalidadPartidoCodigo = ? AND CodigoAsiento IN ("
                + String.join(",", Collections.nCopies(codigos.size(), "?")) + ") FOR UPDATE";
        List<String> estados = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, localidad);
            for (int i = 0; i < codigos.size(); i++) {
                ps.setString(i + 2, codigos.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    estados.add(rs.getString(1));
                }
            }
        }
        return estados;
    }

    public void marcarVendidos(Connection cn, List<String> codigos) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "UPDATE Asientos SET Estado = 'VENDIDO' WHERE CodigoAsiento = ?")) {
            for (String codigo : codigos) {
                ps.setString(1, codigo);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}
