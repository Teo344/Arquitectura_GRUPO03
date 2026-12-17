package ec.edu.monster.datos;

import ec.edu.monster.modelo.CobroQr;
import ec.edu.monster.modelo.PagoQr;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * CobrosQr y PagosQr. "Vencido" se compara con el reloj de la base.
 *
 * @author carlo
 */
public class CobroQrDao {

    private static final String CONSULTA = "SELECT q.[Token], q.[CuentaDestino], cl.[Nombre] + N' ' + cl.[Apellido], q.[Importe], "
            + "q.[Concepto], q.[Referencia], q.[Estado], q.[FechaCreacion], q.[FechaVencimiento], q.[FechaPago], "
            + "CASE WHEN q.[FechaVencimiento] < SYSDATETIME() THEN 1 ELSE 0 END "
            + "FROM [dbo].[CobrosQr] q %s JOIN [dbo].[Cuentas] c ON c.[Numero] = q.[CuentaDestino] "
            + "JOIN [dbo].[Clientes] cl ON cl.[Id] = c.[ClienteId] ";

    private static final String PAGO = "SELECT p.[Token], p.[CuentaOrigen], p.[ClaveIdempotencia], p.[Importe], p.[Fecha], "
            + "p.[MovimientoDebito], p.[MovimientoCredito], c.[Saldo] FROM [dbo].[PagosQr] p "
            + "JOIN [dbo].[Cuentas] c ON c.[Numero] = p.[CuentaOrigen] ";

    public void insertar(Connection cn, String token, String cuenta, BigDecimal importe, String concepto, String referencia,
            int minutos) throws SQLException {
        UtilSql.ejecutar(cn, "INSERT INTO [dbo].[CobrosQr] ([Token], [CuentaDestino], [Importe], [Concepto], [Referencia], "
                + "[Estado], [FechaCreacion], [FechaVencimiento]) "
                + "VALUES (?, ?, ?, ?, ?, N'PENDIENTE', SYSDATETIME(), DATEADD(MINUTE, ?, SYSDATETIME()))",
                token, cuenta, importe, concepto, referencia, minutos);
    }

    public CobroQr buscar(Connection cn, String token) throws SQLException {
        return UtilSql.uno(cn, CONSULTA.formatted("") + "WHERE q.[Token] = ?", CobroQrDao::leer, token);
    }

    /** Igual, pero la fila queda bloqueada hasta el fin de la transacción. */
    public CobroQr buscarBloqueando(Connection cn, String token) throws SQLException {
        return UtilSql.uno(cn, CONSULTA.formatted("WITH (UPDLOCK, ROWLOCK)") + "WHERE q.[Token] = ?", CobroQrDao::leer, token);
    }

    public CobroQr buscarPorReferencia(Connection cn, String referencia) throws SQLException {
        return UtilSql.uno(cn, CONSULTA.formatted("") + "WHERE q.[Referencia] = ?", CobroQrDao::leer, referencia);
    }

    public void marcarPagado(Connection cn, String token) throws SQLException {
        UtilSql.ejecutar(cn, "UPDATE [dbo].[CobrosQr] SET [Estado] = N'PAGADO', [FechaPago] = SYSDATETIME() WHERE [Token] = ?", token);
    }

    public void marcarAnulado(Connection cn, String token) throws SQLException {
        UtilSql.ejecutar(cn, "UPDATE [dbo].[CobrosQr] SET [Estado] = N'ANULADO' WHERE [Token] = ?", token);
    }

    public PagoQr pagoPorClave(Connection cn, String clave) throws SQLException {
        return UtilSql.uno(cn, PAGO + "WHERE p.[ClaveIdempotencia] = ?", CobroQrDao::leerPago, clave);
    }

    public PagoQr pagoDeCobro(Connection cn, String token) throws SQLException {
        return UtilSql.uno(cn, PAGO + "WHERE p.[Token] = ?", CobroQrDao::leerPago, token);
    }

    public void insertarPago(Connection cn, PagoQr pago) throws SQLException {
        UtilSql.ejecutar(cn, "INSERT INTO [dbo].[PagosQr] ([Token], [CuentaOrigen], [ClaveIdempotencia], [Importe], [Fecha], "
                + "[MovimientoDebito], [MovimientoCredito]) VALUES (?, ?, ?, ?, ?, ?, ?)", pago.token(), pago.cuentaOrigen(),
                pago.claveIdempotencia(), pago.importe(), pago.fecha(), pago.movimientoDebito(), pago.movimientoCredito());
    }

    private static PagoQr leerPago(ResultSet rs) throws SQLException {
        return new PagoQr(rs.getString(1), rs.getString(2), rs.getString(3), rs.getBigDecimal(4), UtilSql.fecha(rs, 5),
                rs.getInt(6), rs.getInt(7), rs.getBigDecimal(8), false);
    }

    private static CobroQr leer(ResultSet rs) throws SQLException {
        return new CobroQr(rs.getString(1), rs.getString(2), rs.getString(3), rs.getBigDecimal(4), rs.getString(5), rs.getString(6),
                rs.getString(7), UtilSql.fecha(rs, 8), UtilSql.fecha(rs, 9), UtilSql.fecha(rs, 10), rs.getInt(11) == 1, false);
    }
}
