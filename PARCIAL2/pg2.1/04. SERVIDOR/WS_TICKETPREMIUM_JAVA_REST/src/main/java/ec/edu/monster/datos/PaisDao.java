package ec.edu.monster.datos;

import ec.edu.monster.modelo.Pais;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Consultas de Paises.
 *
 * @author carlo
 */
public class PaisDao {

    private static final String CONSULTA = "SELECT [Codigo], [Nombre], [Continente] FROM [dbo].[Paises] ";

    public List<Pais> listar(Connection cn) throws SQLException {
        return UtilSql.lista(cn, CONSULTA + "ORDER BY [Nombre]", PaisDao::leer);
    }

    public Pais buscar(Connection cn, String codigo) throws SQLException {
        return UtilSql.uno(cn, CONSULTA + "WHERE [Codigo] = ?", PaisDao::leer, codigo);
    }

    public void insertar(Connection cn, Pais p) throws SQLException {
        UtilSql.ejecutar(cn, "INSERT INTO [dbo].[Paises] ([Codigo], [Nombre], [Continente]) VALUES (?, ?, ?)",
                p.codigo(), p.nombre(), p.continente());
    }

    public int actualizar(Connection cn, Pais p) throws SQLException {
        return UtilSql.ejecutar(cn, "UPDATE [dbo].[Paises] SET [Nombre] = ?, [Continente] = ? WHERE [Codigo] = ?",
                p.nombre(), p.continente(), p.codigo());
    }

    public void eliminar(Connection cn, String codigo) throws SQLException {
        UtilSql.ejecutar(cn, "DELETE FROM [dbo].[Paises] WHERE [Codigo] = ?", codigo);
    }

    public boolean tieneEstadios(Connection cn, String codigo) throws SQLException {
        return UtilSql.entero(cn, "SELECT CASE WHEN EXISTS (SELECT 1 FROM [dbo].[Estadios] WITH (UPDLOCK, HOLDLOCK) "
                + "WHERE [PaisCodigo] = ?) THEN 1 ELSE 0 END", codigo) == 1;
    }

    private static Pais leer(ResultSet rs) throws SQLException {
        return new Pais(rs.getString(1), rs.getString(2), rs.getString(3));
    }
}
