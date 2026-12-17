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

    private static final String CONSULTA = "SELECT [Cedula], [Nombre], [Apellido], [FechaNacimiento], [Genero], [Telefono], [Email], "
            + "[PasswordHash], [Rol] FROM [dbo].[Clientes] ";

    public List<Cliente> listar(Connection cn) throws SQLException {
        return UtilSql.lista(cn, CONSULTA + "ORDER BY [Apellido], [Nombre]", ClienteDao::leer);
    }

    public Cliente buscar(Connection cn, String cedula) throws SQLException {
        return UtilSql.uno(cn, CONSULTA + "WHERE [Cedula] = ?", ClienteDao::leer, cedula);
    }

    /** Por cédula o correo; null si no hay ninguno o si coincide con más de uno. */
    public Cliente buscarPorUsuario(Connection cn, String usuario) throws SQLException {
        List<Cliente> lista = UtilSql.lista(cn, CONSULTA + "WHERE [Cedula] = ? OR [Email] = ?", ClienteDao::leer, usuario, usuario);
        return lista.size() == 1 ? lista.get(0) : null;
    }

    public void insertar(Connection cn, Cliente c) throws SQLException {
        UtilSql.ejecutar(cn, "INSERT INTO [dbo].[Clientes] ([Nombre], [Apellido], [FechaNacimiento], [Genero], [Telefono], [Email], [Rol], "
                + "[PasswordHash], [Cedula]) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)", c.nombre(), c.apellido(),
                c.fechaNacimiento().atStartOfDay(), c.genero(), c.telefono(), c.email(), c.rol(), c.passwordHash(), c.cedula());
    }

    /** Sin passwordHash conserva la contraseña anterior. */
    public int actualizar(Connection cn, Cliente c) throws SQLException {
        return UtilSql.ejecutar(cn, "UPDATE [dbo].[Clientes] SET [Nombre] = ?, [Apellido] = ?, [FechaNacimiento] = ?, [Genero] = ?, "
                + "[Telefono] = ?, [Email] = ?, [Rol] = ?, [PasswordHash] = COALESCE(?, [PasswordHash]) WHERE [Cedula] = ?", c.nombre(),
                c.apellido(), c.fechaNacimiento().atStartOfDay(), c.genero(), c.telefono(), c.email(), c.rol(), c.passwordHash(), c.cedula());
    }

    public void eliminar(Connection cn, String cedula) throws SQLException {
        UtilSql.ejecutar(cn, "DELETE FROM [dbo].[Clientes] WHERE [Cedula] = ?", cedula);
    }

    public boolean tieneFacturas(Connection cn, String cedula) throws SQLException {
        return UtilSql.entero(cn, "SELECT CASE WHEN EXISTS (SELECT 1 FROM [dbo].[Facturas] WITH (UPDLOCK, HOLDLOCK) WHERE [ClienteCedula] = ?) "
                + "OR EXISTS (SELECT 1 FROM [dbo].[Asientos] WHERE [ReservadoPor] = ?) THEN 1 ELSE 0 END", cedula, cedula) == 1;
    }

    private static Cliente leer(ResultSet rs) throws SQLException {
        return new Cliente(rs.getString(1), rs.getString(2), rs.getString(3), UtilSql.fecha(rs, 4).toLocalDate(), rs.getString(5),
                rs.getString(6), rs.getString(7), rs.getString(8), rs.getString(9));
    }
}
