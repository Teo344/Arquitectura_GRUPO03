package ec.edu.monster.datos;

import ec.edu.monster.modelo.Cliente;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Tabla Clientes. El hash de la clave se lee y escribe aparte de las demás
 * columnas.
 *
 * @author Mateo Criollo
 */
@ApplicationScoped
public class ClienteDao extends CrudDao<Cliente> {

    /** Cliente con el hash de su clave, solo para el inicio de sesión. */
    public record ConClave(Cliente cliente, String hash) {
    }

    @Override
    protected String tabla() {
        return "Clientes";
    }

    @Override
    protected List<String> columnas() {
        return List.of("Cedula", "Nombre", "Apellido", "FechaNacimiento", "Genero", "Telefono", "Email", "Rol");
    }

    @Override
    protected Cliente mapear(ResultSet rs) throws SQLException {
        return new Cliente(rs.getString(1), rs.getString(2), rs.getString(3), rs.getObject(4, LocalDate.class),
                rs.getString(5), rs.getString(6), rs.getString(7), rs.getString(8), null);
    }

    @Override
    protected Object[] valores(Cliente c) {
        return new Object[]{c.cedula(), c.nombre(), c.apellido(), c.fechaNacimiento(), c.genero(), c.telefono(),
            c.email(), c.rol()};
    }

    /**
     * Crea el cliente y guarda el hash que dejó la validación en clave.
     */
    @Override
    public void crear(Connection cn, Cliente cliente) throws SQLException {
        super.crear(cn, cliente);
        cambiarClave(cn, cliente.cedula(), cliente.clave());
    }

    /**
     * Actualiza los datos y, si vino una clave nueva (ya como hash), también la clave.
     */
    @Override
    public boolean actualizar(Connection cn, Cliente cliente) throws SQLException {
        boolean existe = super.actualizar(cn, cliente);
        if (existe && cliente.clave() != null) {
            cambiarClave(cn, cliente.cedula(), cliente.clave());
        }
        return existe;
    }

    /**
     * Busca por cédula o por correo, para el inicio de sesión.
     */
    public Optional<ConClave> paraIngreso(Connection cn, String usuario) throws SQLException {
        String sql = "SELECT " + String.join(", ", columnas()) + ", PasswordHash FROM Clientes "
                + "WHERE Cedula = ? OR Email = ?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, usuario);
            ps.setString(2, usuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(new ConClave(mapear(rs), rs.getString(9))) : Optional.empty();
            }
        }
    }

    public void cambiarClave(Connection cn, String cedula, String hash) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("UPDATE Clientes SET PasswordHash = ? WHERE Cedula = ?")) {
            ps.setString(1, hash);
            ps.setString(2, cedula);
            ps.executeUpdate();
        }
    }
}
