package ec.edu.monster.datos;

import ec.edu.monster.modelo.UsuarioCliente;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Usuarios de la banca en línea (tabla usuario_cliente, script 05). No filtra por estado: el
 * servicio distingue AUTH-001 (no existe o clave incorrecta) de AUTH-002 (inactivo).
 *
 * @author carlo
 */
@ApplicationScoped
public class UsuarioClienteDao {

    private static final String SQL_BUSCAR = """
            SELECT u.id_usuario, u.codigo_cliente, u.username, u.password_hash, u.rol, u.activo,
                   CONCAT(c.vch_clienombre, ' ', c.vch_cliepaterno, ' ', c.vch_cliematerno)
            FROM usuario_cliente u
            JOIN cliente c ON c.chr_cliecodigo = u.codigo_cliente
            WHERE u.username = ?
            """;

    private static final String SQL_ULTIMO_ACCESO = """
            UPDATE usuario_cliente SET ultimo_acceso = NOW() WHERE id_usuario = ?
            """;

    public Optional<UsuarioCliente> buscar(Connection cn, String usuario) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SQL_BUSCAR)) {
            ps.setString(1, usuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new UsuarioCliente(rs.getLong(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), "ADMIN".equals(rs.getString(5)), rs.getBoolean(6), rs.getString(7)));
            }
        }
    }

    public void registrarAcceso(Connection cn, long idUsuario) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SQL_ULTIMO_ACCESO)) {
            ps.setLong(1, idUsuario);
            ps.executeUpdate();
        }
    }
}
