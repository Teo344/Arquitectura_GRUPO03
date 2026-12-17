package ec.edu.monster.datos;

import ec.edu.monster.modelo.VentaLocalidad;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Resumen de ventas de un partido por localidad.
 *
 * @author carlo
 */
public class ReporteDao {

    public List<VentaLocalidad> ventasPartido(Connection cn, String partido) throws SQLException {
        return UtilSql.lista(cn, "SELECT l.[Codigo], l.[Descripcion], COUNT(*), SUM(CASE WHEN a.[Estado] = N'VENDIDO' THEN 1 ELSE 0 END), "
                + "SUM(CASE WHEN a.[Estado] = N'RESERVADO' THEN 1 ELSE 0 END), COALESCE(SUM(v.[PrecioUnitario]), 0) "
                + "FROM [dbo].[Asientos] a JOIN [dbo].[Localidades] l ON l.[Codigo] = a.[LocalidadCodigo] "
                + "OUTER APPLY (SELECT TOP 1 d.[PrecioUnitario] FROM [dbo].[DetallesFactura] d JOIN [dbo].[Facturas] f ON f.[Numero] = d.[FacturaNumero] "
                + "WHERE d.[AsientoCodigo] = a.[Codigo] AND f.[Estado] = N'PAGADA') v "
                + "WHERE a.[PartidoCodigo] = ? GROUP BY l.[Codigo], l.[Descripcion] ORDER BY l.[Codigo]",
                rs -> new VentaLocalidad(rs.getString(1), rs.getString(2), rs.getInt(3), rs.getInt(4), rs.getInt(5), rs.getBigDecimal(6)), partido);
    }
}
