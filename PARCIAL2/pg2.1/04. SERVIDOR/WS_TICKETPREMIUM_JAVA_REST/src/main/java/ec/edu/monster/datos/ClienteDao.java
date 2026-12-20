package ec.edu.monster.datos;

import ec.edu.monster.modelo.Cliente;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Consultas de Clientes.
 *
 * @author carlo
 */
public class ClienteDao {

    private static final String CONSULTA = "SELECT Cedula, Nombre, Apellido, FechaNacimiento, Genero, Telefono, Email, "
            + "PasswordHash, Rol, Estado FROM Clientes ";

    public List<Cliente> listar(Connection cn) throws SQLException {
        return UtilSql.lista(cn, CONSULTA + "ORDER BY Apellido, Nombre", ClienteDao::leer);
    }

    public Cliente buscar(Connection cn, String cedula) throws SQLException {
        return UtilSql.uno(cn, CONSULTA + "WHERE Cedula = ?", ClienteDao::leer, cedula);
    }

    /** Bloquea al cliente hasta el fin de la transacción: sus reservas simultáneas pasan de una en una. */
    public void bloquear(Connection cn, String cedula) throws SQLException {
        UtilSql.uno(cn, "SELECT Cedula FROM Clientes WHERE Cedula = ? FOR UPDATE", rs -> rs.getString(1), cedula);
    }

    /** Por cédula o correo; null si no hay ninguno o si coincide con más de uno. */
    public Cliente buscarPorUsuario(Connection cn, String usuario) throws SQLException {
        List<Cliente> lista = UtilSql.lista(cn, CONSULTA + "WHERE Cedula = ? OR Email = ?", ClienteDao::leer, usuario, usuario);
        return lista.size() == 1 ? lista.get(0) : null;
    }

    public void insertar(Connection cn, Cliente c) throws SQLException {
        UtilSql.ejecutar(cn, "INSERT INTO Clientes (Nombre, Apellido, FechaNacimiento, Genero, Telefono, Email, Rol, "
                + "PasswordHash, Estado, Cedula) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)", c.nombre(), c.apellido(),
                c.fechaNacimiento().atStartOfDay(), c.genero(), c.telefono(), c.email(), c.rol(), c.passwordHash(), c.estado(), c.cedula());
    }

    /** Sin passwordHash o sin estado conserva los anteriores. */
    public int actualizar(Connection cn, Cliente c) throws SQLException {
        return UtilSql.ejecutar(cn, "UPDATE Clientes SET Nombre = ?, Apellido = ?, FechaNacimiento = ?, Genero = ?, "
                + "Telefono = ?, Email = ?, Rol = ?, PasswordHash = COALESCE(?, PasswordHash), "
                + "Estado = COALESCE(?, Estado) WHERE Cedula = ?", c.nombre(),
                c.apellido(), c.fechaNacimiento().atStartOfDay(), c.genero(), c.telefono(), c.email(), c.rol(), c.passwordHash(), c.estado(), c.cedula());
    }

    public void eliminar(Connection cn, String cedula) throws SQLException {
        UtilSql.ejecutar(cn, "DELETE FROM Clientes WHERE Cedula = ?", cedula);
    }

    /** Bloquea primero la fila padre: nadie le agrega hijos (clave foránea) hasta el fin de la transacción. */
    public boolean tieneFacturas(Connection cn, String cedula) throws SQLException {
        UtilSql.uno(cn, "SELECT Cedula FROM Clientes WHERE Cedula = ? FOR UPDATE", rs -> rs.getString(1), cedula);
        return UtilSql.entero(cn, "SELECT CASE WHEN EXISTS (SELECT 1 FROM Facturas WHERE ClienteCedula = ?) "
                + "OR EXISTS (SELECT 1 FROM Asientos WHERE ReservadoPor = ?) THEN 1 ELSE 0 END", cedula, cedula) == 1;
    }

    private static Cliente leer(ResultSet rs) throws SQLException {
        return new Cliente(rs.getString(1), rs.getString(2), rs.getString(3), UtilSql.fecha(rs, 4).toLocalDate(), rs.getString(5),
                rs.getString(6), rs.getString(7), rs.getString(8), rs.getString(9), rs.getString(10));
    }
}
