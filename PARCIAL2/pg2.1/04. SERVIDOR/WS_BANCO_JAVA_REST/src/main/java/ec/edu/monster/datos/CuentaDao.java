package ec.edu.monster.datos;

import ec.edu.monster.modelo.Cliente;
import ec.edu.monster.modelo.Cuenta;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Cuentas y movimientos que genera un pago con QR.
 *
 * @author carlo
 */
public class CuentaDao {

    private static final String CONSULTA = "SELECT [Numero], [ClienteId], [Tipo], [Saldo] FROM [dbo].[Cuentas] ";

    public Cuenta buscar(Connection cn, String numero) throws SQLException {
        return UtilSql.uno(cn, CONSULTA + "WHERE [Numero] = ?", CuentaDao::leer, numero);
    }

    /** Igual, pero la fila queda bloqueada hasta el fin de la transacción. */
    public Cuenta buscarBloqueando(Connection cn, String numero) throws SQLException {
        return UtilSql.uno(cn, CONSULTA + "WITH (UPDLOCK, ROWLOCK) WHERE [Numero] = ?", CuentaDao::leer, numero);
    }

    public List<Cuenta> deCliente(Connection cn, Cliente cliente) throws SQLException {
        return UtilSql.lista(cn, CONSULTA + "WHERE [ClienteId] = ? ORDER BY [Numero]", CuentaDao::leer, cliente.id());
    }

    /** Suma (o resta, si es negativo) el importe y devuelve el saldo que queda. */
    public BigDecimal sumar(Connection cn, String numero, BigDecimal importe) throws SQLException {
        return UtilSql.uno(cn, "UPDATE [dbo].[Cuentas] SET [Saldo] = [Saldo] + ? OUTPUT inserted.[Saldo] WHERE [Numero] = ?",
                rs -> rs.getBigDecimal(1), importe, numero);
    }

    public int registrarMovimiento(Connection cn, String cuenta, String tipo, BigDecimal monto) throws SQLException {
        return UtilSql.entero(cn, "INSERT INTO [dbo].[Movimientos] ([CuentaNumero], [Tipo], [Monto], [Fecha]) "
                + "OUTPUT inserted.[Codigo] VALUES (?, ?, ?, SYSDATETIME())", cuenta, tipo, monto);
    }

    private static Cuenta leer(ResultSet rs) throws SQLException {
        return new Cuenta(rs.getString(1), rs.getString(2), rs.getString(3), rs.getBigDecimal(4));
    }
}
