package ec.edu.monster.datos;

import static ec.edu.monster.datos.UtilSql.recortar;

import ec.edu.monster.modelo.LocalidadPartido;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * LocalidadesPartido y su registro de movimientos. Decrementar es un UPDATE condicionado (Capacidad
 * &gt;= cantidad): dos ventas simultáneas nunca dejan la disponibilidad negativa.
 *
 * @author carlo
 */
public class LocalidadDao {

    private static final String COLUMNAS = "Codigo, Descripcion, PartidoCodigo, Capacidad, PrecioBase";

    /** Localidades del partido con disponibilidad mayor a cero (punto 4 del PDF). */
    public List<LocalidadPartido> conDisponibilidad(Connection cn, String partido) throws SQLException {
        return UtilSql.lista(cn, "SELECT " + COLUMNAS + " FROM LocalidadesPartido "
                + "WHERE PartidoCodigo = ? AND Capacidad > 0 ORDER BY Codigo", LocalidadDao::leer, partido);
    }

    public LocalidadPartido buscar(Connection cn, String codigo) throws SQLException {
        return UtilSql.uno(cn, "SELECT " + COLUMNAS + " FROM LocalidadesPartido WHERE Codigo = ?",
                LocalidadDao::leer, codigo);
    }

    /** Igual que buscar, pero la fila queda bloqueada hasta el fin de la transacción. */
    public LocalidadPartido buscarBloqueando(Connection cn, String codigo) throws SQLException {
        return UtilSql.uno(cn, "SELECT " + COLUMNAS + " FROM LocalidadesPartido "
                + "WHERE Codigo = ? FOR UPDATE", LocalidadDao::leer, codigo);
    }

    /** Resta la cantidad solo si alcanza; devuelve la nueva disponibilidad o null si no alcanzó. */
    public Integer decrementar(Connection cn, String codigo, int cantidad) throws SQLException {
        int filas = UtilSql.ejecutar(cn, "UPDATE LocalidadesPartido SET Capacidad = Capacidad - ? "
                + "WHERE Codigo = ? AND Capacidad >= ?", cantidad, codigo, cantidad);
        return filas == 0 ? null : disponibilidad(cn, codigo);
    }

    public int sumar(Connection cn, String codigo, int cantidad) throws SQLException {
        UtilSql.ejecutar(cn, "UPDATE LocalidadesPartido SET Capacidad = Capacidad + ? WHERE Codigo = ?", cantidad, codigo);
        return disponibilidad(cn, codigo);
    }

    /** Se lee en la misma transacción del UPDATE: la fila sigue bloqueada. */
    private static Integer disponibilidad(Connection cn, String codigo) throws SQLException {
        return UtilSql.entero(cn, "SELECT Capacidad FROM LocalidadesPartido WHERE Codigo = ?", codigo);
    }

    /** Cantidad registrada para (referencia, localidad, tipo) o null; bloquea la clave hasta el fin de la transacción. */
    public Integer movimiento(Connection cn, String referencia, String localidad, String tipo) throws SQLException {
        return UtilSql.entero(cn, "SELECT Cantidad FROM MovimientosDisponibilidad "
                + "WHERE Referencia = ? AND LocalidadCodigo = ? AND Tipo = ? FOR UPDATE", referencia, localidad, tipo);
    }

    public void registrarMovimiento(Connection cn, String referencia, String localidad, String tipo, int cantidad)
            throws SQLException {
        UtilSql.ejecutar(cn, "INSERT INTO MovimientosDisponibilidad (Referencia, LocalidadCodigo, Tipo, "
                + "Cantidad, Fecha) VALUES (?, ?, ?, ?, NOW(6))", referencia, localidad, tipo, cantidad);
    }

    public void insertar(Connection cn, LocalidadPartido l) throws SQLException {
        UtilSql.ejecutar(cn, "INSERT INTO LocalidadesPartido (Codigo, Descripcion, PartidoCodigo, "
                + "Capacidad, PrecioBase) VALUES (?, ?, ?, ?, ?)", recortar(l.codigo(), 50),
                recortar(l.descripcion(), 100), l.partidoCodigo(), l.disponibilidad(), l.precio());
    }

    /** Cambia la descripción y el precio; la disponibilidad solo la mueven las ventas. */
    public void actualizarDatos(Connection cn, LocalidadPartido l) throws SQLException {
        UtilSql.ejecutar(cn, "UPDATE LocalidadesPartido SET Descripcion = ?, PrecioBase = ? WHERE Codigo = ?",
                recortar(l.descripcion(), 100), l.precio(), l.codigo());
    }

    public void eliminarPorPartido(Connection cn, String partido) throws SQLException {
        UtilSql.ejecutar(cn, "DELETE FROM LocalidadesPartido WHERE PartidoCodigo = ?", partido);
    }

    private static LocalidadPartido leer(ResultSet rs) throws SQLException {
        return new LocalidadPartido(rs.getString(1), rs.getString(2), rs.getString(3), rs.getInt(4), rs.getBigDecimal(5));
    }
}
