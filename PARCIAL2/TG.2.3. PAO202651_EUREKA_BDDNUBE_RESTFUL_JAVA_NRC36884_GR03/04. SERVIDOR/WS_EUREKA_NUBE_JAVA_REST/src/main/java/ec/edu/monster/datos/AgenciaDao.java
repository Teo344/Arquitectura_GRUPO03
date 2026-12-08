package ec.edu.monster.datos;

import ec.edu.monster.modelo.Agencia;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Agencias (tabla agencias, script 07). Solo se leen: una agencia nueva se agrega con un INSERT.
 *
 * @author carlo
 */
@ApplicationScoped
public class AgenciaDao {

    public static final String ACTIVA = "ACTIVA";

    private static final String SELECT = """
            SELECT codigo, nombre, direccion, ciudad, telefono, correo, latitud, longitud, horario,
                   servicios, estado
            FROM agencias
            """;

    /** Agencias ACTIVAS, ordenadas por nombre (MAP02, MAP04). */
    public List<Agencia> listarActivas(Connection cn) throws SQLException {
        List<Agencia> agencias = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement(SELECT + " WHERE estado = ? ORDER BY nombre")) {
            ps.setString(1, ACTIVA);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    agencias.add(agencia(rs));
                }
            }
        }
        return agencias;
    }

    public Optional<Agencia> buscar(Connection cn, String codigo) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SELECT + " WHERE codigo = ?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(agencia(rs)) : Optional.empty();
            }
        }
    }

    private static Agencia agencia(ResultSet rs) throws SQLException {
        return new Agencia(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5),
                rs.getString(6), rs.getBigDecimal(7), rs.getBigDecimal(8), rs.getString(9), rs.getString(10),
                rs.getString(11));
    }
}
