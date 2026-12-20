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
        return UtilSql.lista(cn, "SELECT l.Codigo, l.Descripcion, COUNT(*), SUM(CASE WHEN a.Estado = 'VENDIDO' THEN 1 ELSE 0 END), "
                + "SUM(CASE WHEN a.Estado = 'RESERVADO' THEN 1 ELSE 0 END), COALESCE(SUM(v.PrecioUnitario), 0) "
                + "FROM Asientos a JOIN Localidades l ON l.Codigo = a.LocalidadCodigo "
                + "LEFT JOIN LATERAL (SELECT d.PrecioUnitario FROM DetallesFactura d JOIN Facturas f ON f.Numero = d.FacturaNumero "
                + "WHERE d.AsientoCodigo = a.Codigo AND f.Estado = 'PAGADA' LIMIT 1) v ON TRUE "
                + "WHERE a.PartidoCodigo = ? GROUP BY l.Codigo, l.Descripcion ORDER BY l.Codigo",
                rs -> new VentaLocalidad(rs.getString(1), rs.getString(2), rs.getInt(3), rs.getInt(4), rs.getInt(5), rs.getBigDecimal(6)), partido);
    }
}
