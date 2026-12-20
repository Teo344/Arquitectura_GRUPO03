package ec.edu.monster.datos;

import static ec.edu.monster.datos.UtilSql.recortar;

import ec.edu.monster.modelo.PartidoFutbol;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Consultas de PartidosFutbol.
 *
 * @author carlo
 */
public class PartidoDao {

    private static final String COLUMNAS = "Codigo, EquipoLocal, EquipoVisitante, FechaHora, EstadioCodigo";

    /** Partidos con FechaHora mayor o igual que "hoy" (la fecha de referencia o la del servidor de BD). */
    public List<PartidoFutbol> disponibles(Connection cn, LocalDateTime fechaReferencia) throws SQLException {
        return UtilSql.lista(cn, "SELECT " + COLUMNAS + " FROM PartidosFutbol "
                + "WHERE FechaHora >= COALESCE(?, NOW(6)) ORDER BY FechaHora, Codigo",
                PartidoDao::leer, fechaReferencia);
    }

    public PartidoFutbol buscar(Connection cn, String codigo) throws SQLException {
        return UtilSql.uno(cn, "SELECT " + COLUMNAS + " FROM PartidosFutbol WHERE Codigo = ?",
                PartidoDao::leer, codigo);
    }

    public void insertar(Connection cn, PartidoFutbol p) throws SQLException {
        UtilSql.ejecutar(cn, "INSERT INTO PartidosFutbol (EquipoLocal, EquipoVisitante, FechaHora, "
                + "EstadioCodigo, Codigo) VALUES (?, ?, ?, ?, ?)", recortar(p.equipoLocal(), 100),
                recortar(p.equipoVisitante(), 100), p.fechaHora(), recortar(p.estadioCodigo(), 50), p.codigo());
    }

    public void actualizar(Connection cn, PartidoFutbol p) throws SQLException {
        UtilSql.ejecutar(cn, "UPDATE PartidosFutbol SET EquipoLocal = ?, EquipoVisitante = ?, "
                + "FechaHora = ?, EstadioCodigo = ? WHERE Codigo = ?", recortar(p.equipoLocal(), 100),
                recortar(p.equipoVisitante(), 100), p.fechaHora(), recortar(p.estadioCodigo(), 50), p.codigo());
    }

    public boolean tieneVentas(Connection cn, String codigo) throws SQLException {
        return UtilSql.entero(cn, "SELECT CASE WHEN EXISTS (SELECT 1 FROM MovimientosDisponibilidad m "
                + "JOIN LocalidadesPartido l ON l.Codigo = m.LocalidadCodigo WHERE l.PartidoCodigo = ?) "
                + "THEN 1 ELSE 0 END", codigo) == 1;
    }

    public void eliminar(Connection cn, String codigo) throws SQLException {
        UtilSql.ejecutar(cn, "DELETE FROM PartidosFutbol WHERE Codigo = ?", codigo);
    }

    private static PartidoFutbol leer(ResultSet rs) throws SQLException {
        return new PartidoFutbol(rs.getString(1), rs.getString(2), rs.getString(3), UtilSql.fecha(rs, 4), rs.getString(5));
    }
}
