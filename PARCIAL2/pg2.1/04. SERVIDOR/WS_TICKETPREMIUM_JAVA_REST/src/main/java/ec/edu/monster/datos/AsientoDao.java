package ec.edu.monster.datos;

import ec.edu.monster.modelo.Asiento;
import ec.edu.monster.modelo.ItemCarrito;
import ec.edu.monster.modelo.Partido;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Asientos y su reserva. Cada cambio de estado es un UPDATE condicionado al estado anterior: si dos
 * personas toman el mismo asiento a la vez, solo una lo consigue. La hora es la de la base.
 *
 * @author carlo
 */
public class AsientoDao {

    private static final String COLUMNAS = "a.[Codigo], a.[Fila], a.[Numero], COALESCE(a.[Estado], N'LIBRE'), a.[LocalidadCodigo], "
            + "l.[Descripcion], a.[PartidoCodigo], a.[ReservadoPor] ";
    private static final String ORIGEN = "FROM [dbo].[Asientos] a JOIN [dbo].[Localidades] l ON l.[Codigo] = a.[LocalidadCodigo] ";
    private static final String LIBERAR = "UPDATE [dbo].[Asientos] SET [Estado] = N'LIBRE', [ReservadoPor] = NULL, [TimestampReserva] = NULL "
            + "WHERE [Estado] = N'RESERVADO' AND ";

    /** Los asientos de los carritos vencidos vuelven a estar libres (los de una factura en curso, no). */
    public void liberarVencidos(Connection cn, int minutos) throws SQLException {
        UtilSql.ejecutar(cn, LIBERAR + "([ReservadoPor] IS NULL OR [ReservadoPor] NOT LIKE N'FAC-%') "
                + "AND ([TimestampReserva] IS NULL OR [TimestampReserva] < DATEADD(MINUTE, ?, SYSDATETIME()))", -minutos);
    }

    /** El mapa completo de un partido, con la venta vigente de cada asiento. */
    public List<Asiento> dePartido(Connection cn, String partido) throws SQLException {
        return UtilSql.lista(cn, "SELECT " + COLUMNAS + ", v.[FacturaNumero], v.[ClienteCedula], v.[Cliente], v.[OcupanteNombre], v.[OcupanteCedula] "
                + ORIGEN + "OUTER APPLY (SELECT TOP 1 d.[FacturaNumero], f.[ClienteCedula], c.[Nombre] + N' ' + c.[Apellido] AS [Cliente], "
                + "d.[OcupanteNombre], d.[OcupanteCedula] FROM [dbo].[DetallesFactura] d JOIN [dbo].[Facturas] f ON f.[Numero] = d.[FacturaNumero] "
                + "JOIN [dbo].[Clientes] c ON c.[Cedula] = f.[ClienteCedula] "
                + "WHERE d.[AsientoCodigo] = a.[Codigo] AND f.[Estado] <> N'ANULADA' ORDER BY f.[Fecha] DESC) v "
                + "WHERE a.[PartidoCodigo] = ? ORDER BY a.[LocalidadCodigo], a.[Fila], a.[Numero]",
                rs -> leer(rs, new Asiento.Venta(rs.getString(9), rs.getString(10), rs.getString(11), rs.getString(12), rs.getString(13))), partido);
    }

    public Asiento buscar(Connection cn, String codigo) throws SQLException {
        return UtilSql.uno(cn, "SELECT " + COLUMNAS + ORIGEN + "WHERE a.[Codigo] = ?", AsientoDao::leer, codigo);
    }

    public boolean reservar(Connection cn, String codigo, String cedula) throws SQLException {
        return UtilSql.ejecutar(cn, "UPDATE [dbo].[Asientos] SET [Estado] = N'RESERVADO', [ReservadoPor] = ?, [TimestampReserva] = SYSDATETIME() "
                + "WHERE [Codigo] = ? AND [Estado] = N'LIBRE'", cedula, codigo) == 1;
    }

    public boolean liberar(Connection cn, String codigo, String cedula) throws SQLException {
        return UtilSql.ejecutar(cn, LIBERAR + "[Codigo] = ? AND [ReservadoPor] = ?", codigo, cedula) == 1;
    }

    /** Libera lo que tiene un carrito (cédula) o una factura que no se completó (número). */
    public void liberarDe(Connection cn, String reservadoPor) throws SQLException {
        UtilSql.ejecutar(cn, LIBERAR + "[ReservadoPor] = ?", reservadoPor);
    }

    public int contarCarrito(Connection cn, String cedula) throws SQLException {
        return UtilSql.entero(cn, "SELECT COUNT(*) FROM [dbo].[Asientos] WHERE [Estado] = N'RESERVADO' AND [ReservadoPor] = ?", cedula);
    }

    /** Asientos de un carrito, sin precio (lo pone la Federación). */
    public List<ItemCarrito> reservados(Connection cn, String cedula, int minutos) throws SQLException {
        return UtilSql.lista(cn, "SELECT " + COLUMNAS + ", p.[EquipoLocal], p.[EquipoVisitante], p.[FechaHora], p.[EstadioCodigo], e.[Nombre], "
                + "e.[Ciudad], DATEADD(MINUTE, ?, a.[TimestampReserva]) " + ORIGEN + "JOIN [dbo].[Partidos] p ON p.[Codigo] = a.[PartidoCodigo] "
                + "JOIN [dbo].[Estadios] e ON e.[Codigo] = p.[EstadioCodigo] WHERE a.[Estado] = N'RESERVADO' AND a.[ReservadoPor] = ? "
                + "ORDER BY p.[FechaHora], a.[PartidoCodigo], a.[Codigo]",
                rs -> new ItemCarrito(leer(rs), new Partido(rs.getString(7), rs.getString(9), rs.getString(10), UtilSql.fecha(rs, 11),
                        rs.getString(12), rs.getString(13), rs.getString(14)), null, UtilSql.fecha(rs, 15)), minutos, cedula);
    }

    /** Los asientos del carrito pasan a la factura; devuelve cuántos pasaron. */
    public int apartar(Connection cn, List<String> codigos, String cedula, String factura) throws SQLException {
        List<Object> parametros = new ArrayList<>(List.of(factura, cedula));
        parametros.addAll(codigos);
        return UtilSql.ejecutar(cn, "UPDATE [dbo].[Asientos] SET [ReservadoPor] = ?, [TimestampReserva] = SYSDATETIME() "
                + "WHERE [Estado] = N'RESERVADO' AND [ReservadoPor] = ? AND [Codigo] IN ("
                + String.join(", ", Collections.nCopies(codigos.size(), "?")) + ")", parametros.toArray());
    }

    public void devolverAlCarrito(Connection cn, String factura, String cedula) throws SQLException {
        UtilSql.ejecutar(cn, "UPDATE [dbo].[Asientos] SET [ReservadoPor] = ?, [TimestampReserva] = SYSDATETIME() "
                + "WHERE [Estado] = N'RESERVADO' AND [ReservadoPor] = ?", cedula, factura);
    }

    /** Vende los asientos apartados para la factura; devuelve cuántos. */
    public int vender(Connection cn, String factura) throws SQLException {
        return UtilSql.ejecutar(cn, "UPDATE [dbo].[Asientos] SET [Estado] = N'VENDIDO', [ReservadoPor] = NULL, [TimestampReserva] = NULL "
                + "WHERE [Estado] = N'RESERVADO' AND [ReservadoPor] = ?", factura);
    }

    /** Asientos apartados para una factura que nunca se guardó (la compra se interrumpió). */
    public List<Asiento> huerfanos(Connection cn, int minutos) throws SQLException {
        return UtilSql.lista(cn, "SELECT " + COLUMNAS + ORIGEN + "WHERE a.[Estado] = N'RESERVADO' AND a.[ReservadoPor] LIKE N'FAC-%' "
                + "AND a.[TimestampReserva] < DATEADD(MINUTE, ?, SYSDATETIME()) "
                + "AND NOT EXISTS (SELECT 1 FROM [dbo].[Facturas] f WHERE f.[Numero] = a.[ReservadoPor])", AsientoDao::leer, -minutos);
    }

    private static Asiento leer(ResultSet rs) throws SQLException {
        return leer(rs, null);
    }

    private static Asiento leer(ResultSet rs, Asiento.Venta venta) throws SQLException {
        return new Asiento(rs.getString(1), rs.getString(2), rs.getInt(3), rs.getString(4), rs.getString(5), rs.getString(6),
                rs.getString(7), rs.getString(8), venta);
    }
}
