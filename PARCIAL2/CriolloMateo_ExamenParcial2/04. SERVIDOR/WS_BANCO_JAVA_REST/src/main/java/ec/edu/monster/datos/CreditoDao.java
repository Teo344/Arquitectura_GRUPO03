package ec.edu.monster.datos;

import ec.edu.monster.modelo.Credito;
import ec.edu.monster.modelo.Cuota;
import jakarta.enterprise.context.ApplicationScoped;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Créditos y su tabla de amortización (Creditos + Amortizaciones).
 *
 * @author Mateo Criollo
 */
@ApplicationScoped
public class CreditoDao {

    public int insertar(Connection cn, String clienteId, BigDecimal monto, int plazo, BigDecimal tasa,
            LocalDateTime fecha, String referencia, List<Cuota> cuotas) throws SQLException {
        String sql = """
                INSERT INTO Creditos (ClienteId, Monto, PlazoMeses, TasaAnual, FechaAprobacion, Estado, Referencia)
                VALUES (?, ?, ?, ?, ?, 'ACTIVO', ?)
                """;
        int codigo;
        try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, clienteId);
            ps.setBigDecimal(2, monto);
            ps.setInt(3, plazo);
            ps.setBigDecimal(4, tasa);
            ps.setTimestamp(5, Timestamp.valueOf(fecha));
            ps.setString(6, referencia);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                codigo = rs.getInt(1);
            }
        }
        String sqlCuota = """
                INSERT INTO Amortizaciones (CreditoCodigo, NumeroCuota, ValorCuota, Interes, Capital, Saldo, FechaPago)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = cn.prepareStatement(sqlCuota)) {
            for (Cuota c : cuotas) {
                ps.setInt(1, codigo);
                ps.setInt(2, c.numero());
                ps.setBigDecimal(3, c.valorCuota());
                ps.setBigDecimal(4, c.interes());
                ps.setBigDecimal(5, c.capital());
                ps.setBigDecimal(6, c.saldo());
                ps.setDate(7, Date.valueOf(c.fechaPago()));
                ps.addBatch();
            }
            ps.executeBatch();
        }
        return codigo;
    }

    public Optional<Credito> buscar(Connection cn, int codigo) throws SQLException {
        String sql = """
                SELECT cr.Codigo, c.Cedula, cr.Monto, cr.PlazoMeses, cr.TasaAnual, cr.FechaAprobacion, cr.Estado,
                       cr.Referencia
                FROM Creditos cr JOIN Clientes c ON c.Id = cr.ClienteId WHERE cr.Codigo = ?
                """;
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Credito(rs.getInt(1), rs.getString(2), rs.getBigDecimal(3), rs.getInt(4),
                        rs.getBigDecimal(5), rs.getTimestamp(6).toLocalDateTime(), rs.getString(7), rs.getString(8),
                        cuotas(cn, codigo)));
            }
        }
    }

    private static List<Cuota> cuotas(Connection cn, int codigo) throws SQLException {
        String sql = """
                SELECT NumeroCuota, ValorCuota, Interes, Capital, Saldo, FechaPago FROM Amortizaciones
                WHERE CreditoCodigo = ? ORDER BY NumeroCuota
                """;
        List<Cuota> cuotas = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cuotas.add(new Cuota(rs.getInt(1), rs.getBigDecimal(2), rs.getBigDecimal(3), rs.getBigDecimal(4),
                            rs.getBigDecimal(5), rs.getDate(6).toLocalDate()));
                }
            }
        }
        return cuotas;
    }
}
