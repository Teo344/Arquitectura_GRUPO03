package ec.edu.monster.modelo;

/**
 * Usuario de la banca en línea (tabla usuario_cliente, script 05). hashClave es BCrypt.
 * administrador: rol ADMIN del taller; en EurekaBank v2 la administración la hace el cajero, así
 * que solo se informa.
 *
 * @author carlo
 */
public record UsuarioCliente(long id, String codigoCliente, String usuario, String hashClave,
        boolean administrador, boolean activo, String nombreCliente) {
}
