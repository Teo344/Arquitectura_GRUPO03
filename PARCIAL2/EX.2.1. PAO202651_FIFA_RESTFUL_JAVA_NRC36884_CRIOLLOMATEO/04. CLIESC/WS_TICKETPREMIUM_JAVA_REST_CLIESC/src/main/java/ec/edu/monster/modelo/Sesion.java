package ec.edu.monster.modelo;


/**
 * Sesión iniciada en TicketPremium: el token va en "Authorization: Bearer".
 *
 * @author Mateo Criollo
 */
public record Sesion(String token, String expiraEn, String cedula, String nombre, String rol) {

    public boolean esAdmin() {
        return "ADMIN".equals(rol);
    }
}
