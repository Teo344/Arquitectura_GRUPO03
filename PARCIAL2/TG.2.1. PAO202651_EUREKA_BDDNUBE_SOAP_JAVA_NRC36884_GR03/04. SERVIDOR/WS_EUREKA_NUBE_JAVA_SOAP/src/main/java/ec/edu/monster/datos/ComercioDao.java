package ec.edu.monster.datos;

import ec.edu.monster.modelo.CodigoQR;
import ec.edu.monster.modelo.Cuenta;
import ec.edu.monster.modelo.Establecimiento;
import jakarta.enterprise.context.ApplicationScoped;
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
 * Establecimientos y sus códigos QR (tablas establecimientos y codigos_qr, script 06).
 *
 * @author carlo
 */
@ApplicationScoped
public class ComercioDao {

    private static final String SELECT_ESTABLECIMIENTO = """
            SELECT e.id_establecimiento, e.nombre, e.ruc, e.direccion, e.telefono, e.correo,
                   e.cuenta_receptora, c.chr_cliecodigo, c.chr_monecodigo, e.estado
            FROM establecimientos e
            JOIN cuenta c ON c.chr_cuencodigo = e.cuenta_receptora
            """;

    private static final String SELECT_QR = """
            SELECT id_qr, id_establecimiento, token, estado, fecha_creacion, fecha_expiracion
            FROM codigos_qr
            """;

    /** Todos los establecimientos (cajero) ordenados por nombre. */
    public List<Establecimiento> listar(Connection cn) throws SQLException {
        return establecimientos(cn, SELECT_ESTABLECIMIENTO + " ORDER BY e.nombre", null);
    }

    /** Establecimientos cuya cuenta receptora es del cliente (dueño del comercio). */
    public List<Establecimiento> listarDeCliente(Connection cn, String codigoCliente) throws SQLException {
        return establecimientos(cn, SELECT_ESTABLECIMIENTO + " WHERE c.chr_cliecodigo = ? ORDER BY e.nombre",
                codigoCliente);
    }

    public Optional<Establecimiento> buscar(Connection cn, long id) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SELECT_ESTABLECIMIENTO + " WHERE e.id_establecimiento = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(establecimiento(rs)) : Optional.empty();
            }
        }
    }

    public List<CodigoQR> listarQR(Connection cn, long idEstablecimiento) throws SQLException {
        List<CodigoQR> codigos = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement(SELECT_QR + " WHERE id_establecimiento = ? ORDER BY id_qr")) {
            ps.setLong(1, idEstablecimiento);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    codigos.add(qr(rs));
                }
            }
        }
        return codigos;
    }

    public Optional<CodigoQR> buscarQR(Connection cn, long idQr) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SELECT_QR + " WHERE id_qr = ?")) {
            ps.setLong(1, idQr);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(qr(rs)) : Optional.empty();
            }
        }
    }

    public Optional<CodigoQR> buscarQRPorToken(Connection cn, String token) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SELECT_QR + " WHERE token = ?")) {
            ps.setString(1, token);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(qr(rs)) : Optional.empty();
            }
        }
    }

    /** Inserta un QR ACTIVO sin vencimiento y devuelve su id. */
    public long insertarQR(Connection cn, long idEstablecimiento, String token) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "INSERT INTO codigos_qr (id_establecimiento, token, estado) VALUES (?, ?, 'ACTIVO')",
                PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, idEstablecimiento);
            ps.setString(2, token);
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                claves.next();
                return claves.getLong(1);
            }
        }
    }

    public int cambiarEstadoQR(Connection cn, long idQr, String estado) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("UPDATE codigos_qr SET estado = ? WHERE id_qr = ?")) {
            ps.setString(1, estado);
            ps.setLong(2, idQr);
            return ps.executeUpdate();
        }
    }

    private static List<Establecimiento> establecimientos(Connection cn, String sql, String parametro)
            throws SQLException {
        List<Establecimiento> lista = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            if (parametro != null) {
                ps.setString(1, parametro);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(establecimiento(rs));
                }
            }
        }
        return lista;
    }

    private static Establecimiento establecimiento(ResultSet rs) throws SQLException {
        return new Establecimiento(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getString(4),
                rs.getString(5), rs.getString(6), rs.getString(7), rs.getString(8),
                Cuenta.codigoIso(rs.getString(9)), rs.getString(10));
    }

    private static CodigoQR qr(ResultSet rs) throws SQLException {
        return new CodigoQR(rs.getLong(1), rs.getLong(2), rs.getString(3), rs.getString(4),
                fecha(rs.getTimestamp(5)), fecha(rs.getTimestamp(6)));
    }

    private static LocalDateTime fecha(Timestamp marca) {
        return marca == null ? null : marca.toLocalDateTime();
    }
}
