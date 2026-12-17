package ec.edu.monster.vista;

/**
 * Sesión de un usuario; token y expiraEn (UTC) solo al iniciarla.
 *
 * @author carlo
 */
public class SesionDto {

    public String token;
    public String expiraEn;
    public String cedula;
    public String nombre;
    public String email;
    public String rol;
}
