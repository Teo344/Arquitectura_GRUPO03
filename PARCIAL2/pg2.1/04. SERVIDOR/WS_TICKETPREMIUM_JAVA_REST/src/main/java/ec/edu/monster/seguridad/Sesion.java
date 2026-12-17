package ec.edu.monster.seguridad;

import ec.edu.monster.modelo.Roles;

/**
 * Usuario autenticado de una petición.
 *
 * @author carlo
 */
public record Sesion(String cedula, String nombre, String email, String rol) {

    public boolean esAdmin() {
        return Roles.ADMIN.equals(rol);
    }
}
