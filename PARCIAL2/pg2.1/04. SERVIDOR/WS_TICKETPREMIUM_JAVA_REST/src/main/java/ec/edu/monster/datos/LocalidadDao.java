package ec.edu.monster.datos;

import ec.edu.monster.modelo.Localidad;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Consultas de Localidades.
 *
 * @author carlo
 */
public class LocalidadDao {

    private static final String CONSULTA = "SELECT Codigo, Descripcion, Capacidad, PrecioBase, EstadioCodigo FROM Localidades ";

    /** Las de un estadio, o todas si es null. */
    public List<Localidad> listar(Connection cn, String estadio) throws SQLException {
        return UtilSql.lista(cn, CONSULTA + "WHERE (? IS NULL OR EstadioCodigo = ?) ORDER BY EstadioCodigo, Codigo",
                LocalidadDao::leer, estadio, estadio);
    }

    public Localidad buscar(Connection cn, String codigo) throws SQLException {
        return UtilSql.uno(cn, CONSULTA + "WHERE Codigo = ?", LocalidadDao::leer, codigo);
    }

    public void insertar(Connection cn, Localidad l) throws SQLException {
        UtilSql.ejecutar(cn, "INSERT INTO Localidades (Codigo, Descripcion, Capacidad, PrecioBase, EstadioCodigo) "
                + "VALUES (?, ?, ?, ?, ?)", l.codigo(), l.descripcion(), l.capacidad(), l.precioBase(), l.estadioCodigo());
    }

    public void actualizar(Connection cn, Localidad l) throws SQLException {
        UtilSql.ejecutar(cn, "UPDATE Localidades SET Descripcion = ?, Capacidad = ?, PrecioBase = ?, EstadioCodigo = ? "
                + "WHERE Codigo = ?", l.descripcion(), l.capacidad(), l.precioBase(), l.estadioCodigo(), l.codigo());
    }

    public void eliminar(Connection cn, String codigo) throws SQLException {
        UtilSql.ejecutar(cn, "DELETE FROM Localidades WHERE Codigo = ?", codigo);
    }

    /** Bloquea primero la fila padre: nadie le agrega hijos (clave foránea) hasta el fin de la transacción. */
    public boolean tieneAsientos(Connection cn, String codigo) throws SQLException {
        UtilSql.uno(cn, "SELECT Codigo FROM Localidades WHERE Codigo = ? FOR UPDATE", rs -> rs.getString(1), codigo);
        return UtilSql.entero(cn, "SELECT CASE WHEN EXISTS (SELECT 1 FROM Asientos "
                + "WHERE LocalidadCodigo = ?) THEN 1 ELSE 0 END", codigo) == 1;
    }

    /** Asientos de la localidad en cada partido (el mayor, si cambian). */
    public int asientosPorPartido(Connection cn, String codigo) throws SQLException {
        return UtilSql.entero(cn, "SELECT COALESCE(MAX(t.Asientos), 0) FROM (SELECT COUNT(*) AS Asientos FROM Asientos "
                + "WHERE LocalidadCodigo = ? GROUP BY PartidoCodigo) t", codigo);
    }

    private static Localidad leer(ResultSet rs) throws SQLException {
        return new Localidad(rs.getString(1), rs.getString(2), rs.getInt(3), rs.getBigDecimal(4), rs.getString(5));
    }
}
