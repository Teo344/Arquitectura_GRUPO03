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

    private static final String CONSULTA = "SELECT Codigo, Nombre, Continente FROM Paises ";

    public List<Pais> listar(Connection cn) throws SQLException {
        return UtilSql.lista(cn, CONSULTA + "ORDER BY Nombre", PaisDao::leer);
    }

    public Pais buscar(Connection cn, String codigo) throws SQLException {
        return UtilSql.uno(cn, CONSULTA + "WHERE Codigo = ?", PaisDao::leer, codigo);
    }

    public void insertar(Connection cn, Pais p) throws SQLException {
        UtilSql.ejecutar(cn, "INSERT INTO Paises (Codigo, Nombre, Continente) VALUES (?, ?, ?)",
                p.codigo(), p.nombre(), p.continente());
    }

    public int actualizar(Connection cn, Pais p) throws SQLException {
        return UtilSql.ejecutar(cn, "UPDATE Paises SET Nombre = ?, Continente = ? WHERE Codigo = ?",
                p.nombre(), p.continente(), p.codigo());
    }

    public void eliminar(Connection cn, String codigo) throws SQLException {
        UtilSql.ejecutar(cn, "DELETE FROM Paises WHERE Codigo = ?", codigo);
    }

    /** Bloquea primero la fila padre: nadie le agrega hijos (clave foránea) hasta el fin de la transacción. */
    public boolean tieneEstadios(Connection cn, String codigo) throws SQLException {
        UtilSql.uno(cn, "SELECT Codigo FROM Paises WHERE Codigo = ? FOR UPDATE", rs -> rs.getString(1), codigo);
        return UtilSql.entero(cn, "SELECT CASE WHEN EXISTS (SELECT 1 FROM Estadios "
                + "WHERE PaisCodigo = ?) THEN 1 ELSE 0 END", codigo) == 1;
    }

    private static Pais leer(ResultSet rs) throws SQLException {
        return new Pais(rs.getString(1), rs.getString(2), rs.getString(3));
    }
}
