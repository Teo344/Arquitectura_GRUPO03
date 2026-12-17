package ec.edu.monster.datos;

import ec.edu.monster.modelo.Partido;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Consultas de Partidos y generación de sus asientos.
 *
 * @author carlo
 */
public class PartidoDao {

    private static final String CONSULTA = "SELECT p.[Codigo], p.[EquipoLocal], p.[EquipoVisitante], p.[FechaHora], p.[EstadioCodigo], "
            + "e.[Nombre], e.[Ciudad] FROM [dbo].[Partidos] p JOIN [dbo].[Estadios] e ON e.[Codigo] = p.[EstadioCodigo] ";

    public List<Partido> listar(Connection cn) throws SQLException {
        return UtilSql.lista(cn, CONSULTA + "ORDER BY p.[FechaHora], p.[Codigo]", PartidoDao::leer);
    }

    public Partido buscar(Connection cn, String codigo) throws SQLException {
        return UtilSql.uno(cn, CONSULTA + "WHERE p.[Codigo] = ?", PartidoDao::leer, codigo);
    }

    public void insertar(Connection cn, Partido p) throws SQLException {
        UtilSql.ejecutar(cn, "INSERT INTO [dbo].[Partidos] ([Codigo], [EquipoLocal], [EquipoVisitante], [FechaHora], [EstadioCodigo]) "
                + "VALUES (?, ?, ?, ?, ?)", p.codigo(), p.equipoLocal(), p.equipoVisitante(), p.fechaHora(), p.estadioCodigo());
    }

    public void actualizar(Connection cn, Partido p) throws SQLException {
        UtilSql.ejecutar(cn, "UPDATE [dbo].[Partidos] SET [EquipoLocal] = ?, [EquipoVisitante] = ?, [FechaHora] = ?, [EstadioCodigo] = ? "
                + "WHERE [Codigo] = ?", p.equipoLocal(), p.equipoVisitante(), p.fechaHora(), p.estadioCodigo(), p.codigo());
    }

    public void eliminar(Connection cn, String codigo) throws SQLException {
        UtilSql.ejecutar(cn, "DELETE FROM [dbo].[Partidos] WHERE [Codigo] = ?", codigo);
    }

    /** Asientos vendidos, reservados o que estuvieron en alguna factura. */
    public boolean tieneVentas(Connection cn, String codigo) throws SQLException {
        return UtilSql.entero(cn, "SELECT CASE WHEN EXISTS (SELECT 1 FROM [dbo].[Asientos] a WITH (UPDLOCK, HOLDLOCK) WHERE a.[PartidoCodigo] = ? "
                + "AND (a.[Estado] <> N'LIBRE' OR EXISTS (SELECT 1 FROM [dbo].[DetallesFactura] d WHERE d.[AsientoCodigo] = a.[Codigo]))) "
                + "THEN 1 ELSE 0 END", codigo) == 1;
    }

    public void eliminarAsientos(Connection cn, String codigo) throws SQLException {
        UtilSql.ejecutar(cn, "DELETE FROM [dbo].[Asientos] WHERE [PartidoCodigo] = ?", codigo);
    }

    public void insertarAsiento(Connection cn, String codigo, String fila, int numero, String localidad, String partido) throws SQLException {
        UtilSql.ejecutar(cn, "INSERT INTO [dbo].[Asientos] ([Codigo], [Fila], [Numero], [Estado], [LocalidadCodigo], [PartidoCodigo]) "
                + "VALUES (?, ?, ?, N'LIBRE', ?, ?)", codigo, fila, numero, localidad, partido);
    }

    public int contarAsientos(Connection cn, String codigo) throws SQLException {
        return UtilSql.entero(cn, "SELECT COUNT(*) FROM [dbo].[Asientos] WHERE [PartidoCodigo] = ?", codigo);
    }

    private static Partido leer(ResultSet rs) throws SQLException {
        return new Partido(rs.getString(1), rs.getString(2), rs.getString(3), UtilSql.fecha(rs, 4), rs.getString(5), rs.getString(6),
                rs.getString(7));
    }
}
