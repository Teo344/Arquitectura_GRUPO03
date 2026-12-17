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

    private static final String CONSULTA = "SELECT [Codigo], [Descripcion], [Capacidad], [PrecioBase], [EstadioCodigo] FROM [dbo].[Localidades] ";

    /** Las de un estadio, o todas si es null. */
    public List<Localidad> listar(Connection cn, String estadio) throws SQLException {
        return UtilSql.lista(cn, CONSULTA + "WHERE (? IS NULL OR [EstadioCodigo] = ?) ORDER BY [EstadioCodigo], [Codigo]",
                LocalidadDao::leer, estadio, estadio);
    }

    public Localidad buscar(Connection cn, String codigo) throws SQLException {
        return UtilSql.uno(cn, CONSULTA + "WHERE [Codigo] = ?", LocalidadDao::leer, codigo);
    }

    public void insertar(Connection cn, Localidad l) throws SQLException {
        UtilSql.ejecutar(cn, "INSERT INTO [dbo].[Localidades] ([Codigo], [Descripcion], [Capacidad], [PrecioBase], [EstadioCodigo]) "
                + "VALUES (?, ?, ?, ?, ?)", l.codigo(), l.descripcion(), l.capacidad(), l.precioBase(), l.estadioCodigo());
    }

    public void actualizar(Connection cn, Localidad l) throws SQLException {
        UtilSql.ejecutar(cn, "UPDATE [dbo].[Localidades] SET [Descripcion] = ?, [Capacidad] = ?, [PrecioBase] = ?, [EstadioCodigo] = ? "
                + "WHERE [Codigo] = ?", l.descripcion(), l.capacidad(), l.precioBase(), l.estadioCodigo(), l.codigo());
    }

    public void eliminar(Connection cn, String codigo) throws SQLException {
        UtilSql.ejecutar(cn, "DELETE FROM [dbo].[Localidades] WHERE [Codigo] = ?", codigo);
    }

    public boolean tieneAsientos(Connection cn, String codigo) throws SQLException {
        return UtilSql.entero(cn, "SELECT CASE WHEN EXISTS (SELECT 1 FROM [dbo].[Asientos] WITH (UPDLOCK, HOLDLOCK) "
                + "WHERE [LocalidadCodigo] = ?) THEN 1 ELSE 0 END", codigo) == 1;
    }

    private static Localidad leer(ResultSet rs) throws SQLException {
        return new Localidad(rs.getString(1), rs.getString(2), rs.getInt(3), rs.getBigDecimal(4), rs.getString(5));
    }
}
