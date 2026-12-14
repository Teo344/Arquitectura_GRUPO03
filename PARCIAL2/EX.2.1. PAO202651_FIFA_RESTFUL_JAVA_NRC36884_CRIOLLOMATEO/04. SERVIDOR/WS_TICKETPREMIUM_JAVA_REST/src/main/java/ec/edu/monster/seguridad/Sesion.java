package ec.edu.monster.seguridad;

/**
 * Usuario autenticado que acompaña a un token. Las compras se registran con
 * esta cédula, nunca con una que llegue en el cuerpo de la petición.
 *
 * @author Mateo Criollo
 */
public record Sesion(String cedula, String nombre, String rol) {

    public boolean esAdmin() {
        return "ADMIN".equals(rol);
    }
}
