package ec.edu.monster.datos;

import ec.edu.monster.modelo.Estadio;
import ec.edu.monster.modelo.PuntoPartida;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Consultas de Estadios y PuntosPartida.
 *
 * @author carlo
 */
public class EstadioDao {

    private static final String CONSULTA = "SELECT e.Codigo, e.Nombre, e.Ciudad, e.CapacidadTotal, e.PaisCodigo, p.Nombre, "
            + "e.Latitud, e.Longitud FROM Estadios e JOIN Paises p ON p.Codigo = e.PaisCodigo ";

    public List<Estadio> listar(Connection cn) throws SQLException {
        return UtilSql.lista(cn, CONSULTA + "ORDER BY e.Codigo", EstadioDao::leer);
    }

    public Estadio buscar(Connection cn, String codigo) throws SQLException {
        return UtilSql.uno(cn, CONSULTA + "WHERE e.Codigo = ?", EstadioDao::leer, codigo);
    }

    public void insertar(Connection cn, Estadio e) throws SQLException {
        UtilSql.ejecutar(cn, "INSERT INTO Estadios (Codigo, Nombre, Ciudad, CapacidadTotal, PaisCodigo, "
                + "Latitud, Longitud) VALUES (?, ?, ?, ?, ?, ?, ?)", e.codigo(), e.nombre(), e.ciudad(), e.capacidadTotal(),
                e.paisCodigo(), e.latitud(), e.longitud());
    }

    /** Sin coordenadas conserva las anteriores. */
    public int actualizar(Connection cn, Estadio e) throws SQLException {
        return UtilSql.ejecutar(cn, "UPDATE Estadios SET Nombre = ?, Ciudad = ?, CapacidadTotal = ?, PaisCodigo = ?, "
                + "Latitud = COALESCE(?, Latitud), Longitud = COALESCE(?, Longitud) WHERE Codigo = ?", e.nombre(), e.ciudad(),
                e.capacidadTotal(), e.paisCodigo(), e.latitud(), e.longitud(), e.codigo());
    }

    public void eliminar(Connection cn, String codigo) throws SQLException {
        UtilSql.ejecutar(cn, "DELETE FROM Estadios WHERE Codigo = ?", codigo);
    }

    /** Bloquea primero la fila padre: nadie le agrega hijos (clave foránea) hasta el fin de la transacción. */
    public boolean tieneDependientes(Connection cn, String codigo) throws SQLException {
        UtilSql.uno(cn, "SELECT Codigo FROM Estadios WHERE Codigo = ? FOR UPDATE", rs -> rs.getString(1), codigo);
        return UtilSql.entero(cn, "SELECT CASE WHEN EXISTS (SELECT 1 FROM Localidades WHERE EstadioCodigo = ?) "
                + "OR EXISTS (SELECT 1 FROM Partidos WHERE EstadioCodigo = ?) THEN 1 ELSE 0 END",
                codigo, codigo) == 1;
    }

    /** El primer punto de partida de cada estadio, por código de estadio. */
    public Map<String, PuntoPartida> puntosPartida(Connection cn) throws SQLException {
        Map<String, PuntoPartida> mapa = new HashMap<>();
        UtilSql.lista(cn, "SELECT Codigo, EstadioCodigo, Nombre, Latitud, Longitud FROM PuntosPartida ORDER BY Codigo",
                rs -> new PuntoPartida(rs.getString(1), rs.getString(2), rs.getString(3), rs.getBigDecimal(4), rs.getBigDecimal(5)))
                .forEach(p -> mapa.putIfAbsent(p.estadioCodigo(), p));
        return mapa;
    }

    private static Estadio leer(ResultSet rs) throws SQLException {
        return new Estadio(rs.getString(1), rs.getString(2), rs.getString(3), rs.getInt(4), rs.getString(5), rs.getString(6),
                rs.getBigDecimal(7), rs.getBigDecimal(8));
    }
}
