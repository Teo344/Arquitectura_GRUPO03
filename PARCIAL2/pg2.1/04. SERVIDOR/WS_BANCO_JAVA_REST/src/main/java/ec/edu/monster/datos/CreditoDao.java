package ec.edu.monster.datos;

import ec.edu.monster.modelo.Cliente;
import ec.edu.monster.modelo.Credito;
import ec.edu.monster.modelo.Cuota;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Creditos y su tabla de amortización (Amortizaciones).
 *
 * @author carlo
 */
public class CreditoDao {

    private static final String CONSULTA = "SELECT cr.Codigo, cl.Cedula, CONCAT(cl.Nombre, ' ', cl.Apellido), cr.Monto, "
            + "cr.PlazoMeses, cr.TasaAnual, cr.FechaAprobacion, cr.Estado, cr.Referencia "
            + "FROM Creditos cr JOIN Clientes cl ON cl.Id = cr.ClienteId ";

    public int insertar(Connection cn, Cliente cliente, BigDecimal monto, int plazo, BigDecimal tasa, String referencia)
            throws SQLException {
        return UtilSql.insertar(cn, "INSERT INTO Creditos (ClienteId, Monto, PlazoMeses, TasaAnual, "
                + "FechaAprobacion, Estado, Referencia) VALUES (?, ?, ?, ?, NOW(6), 'ACTIVO', ?)",
                cliente.id(), monto, plazo, tasa, referencia);
    }

    public void insertarCuota(Connection cn, int credito, Cuota cuota) throws SQLException {
        UtilSql.ejecutar(cn, "INSERT INTO Amortizaciones (CreditoCodigo, NumeroCuota, ValorCuota, FechaPago, "
                + "InteresPagado, CapitalPagado, Saldo) VALUES (?, ?, ?, ?, ?, ?, ?)", credito, cuota.numero(),
                cuota.valorCuota(), cuota.fechaPago().atStartOfDay(), cuota.interesPagado(), cuota.capitalPagado(), cuota.saldo());
    }

    public Credito buscar(Connection cn, int codigo) throws SQLException {
        return UtilSql.uno(cn, CONSULTA + "WHERE cr.Codigo = ?", CreditoDao::leer, codigo);
    }

    /** Igual, pero la fila queda bloqueada hasta el fin de la transacción. */
    public Credito buscarBloqueando(Connection cn, int codigo) throws SQLException {
        return UtilSql.uno(cn, CONSULTA + "WHERE cr.Codigo = ? FOR UPDATE OF cr", CreditoDao::leer, codigo);
    }

    public Credito buscarPorReferencia(Connection cn, String referencia) throws SQLException {
        return UtilSql.uno(cn, CONSULTA + "WHERE cr.Referencia = ?", CreditoDao::leer, referencia);
    }

    public List<Credito> deCliente(Connection cn, String cedula) throws SQLException {
        return UtilSql.lista(cn, CONSULTA + "WHERE cl.Cedula = ? ORDER BY cr.FechaAprobacion DESC",
                CreditoDao::leer, cedula);
    }

    public List<Cuota> cuotas(Connection cn, int credito) throws SQLException {
        return UtilSql.lista(cn, "SELECT NumeroCuota, ValorCuota, InteresPagado, CapitalPagado, Saldo, FechaPago, FechaCancelacion "
                + "FROM Amortizaciones WHERE CreditoCodigo = ? ORDER BY NumeroCuota",
                rs -> new Cuota(rs.getInt(1), rs.getBigDecimal(2), rs.getBigDecimal(3), rs.getBigDecimal(4), rs.getBigDecimal(5),
                        UtilSql.fecha(rs, 6).toLocalDate(), UtilSql.fecha(rs, 7)), credito);
    }

    /** Marca la cuota como pagada; false si ya lo estaba. */
    public boolean pagarCuota(Connection cn, int credito, int numero, String cuenta) throws SQLException {
        return UtilSql.ejecutar(cn, "UPDATE Amortizaciones SET FechaCancelacion = NOW(6), CuentaPago = ? "
                + "WHERE CreditoCodigo = ? AND NumeroCuota = ? AND FechaCancelacion IS NULL", cuenta, credito, numero) == 1;
    }

    public void cambiarEstado(Connection cn, int codigo, String estado) throws SQLException {
        UtilSql.ejecutar(cn, "UPDATE Creditos SET Estado = ? WHERE Codigo = ?", estado, codigo);
    }

    private static Credito leer(ResultSet rs) throws SQLException {
        return new Credito(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getBigDecimal(4), rs.getInt(5), rs.getBigDecimal(6),
                UtilSql.fecha(rs, 7), rs.getString(8), rs.getString(9), List.of(), false);
    }
}
