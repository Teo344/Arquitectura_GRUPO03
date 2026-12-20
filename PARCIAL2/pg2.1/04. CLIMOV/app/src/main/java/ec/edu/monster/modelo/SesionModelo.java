package ec.edu.monster.modelo;

import java.io.Serializable;
import java.time.Instant;

/**
 * Sesión activa. El token solo lo usa la capa de servicio para la cabecera Authorization; la vista
 * nunca lo muestra. rol: ADMIN o CLIENTE; el menú depende de él.
 *
 * @author Antonio Revilla
 */
public class SesionModelo implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String ADMIN = "ADMIN";
    public static final String CLIENTE = "CLIENTE";

    private final String token;
    private final Instant expiraEn;
    private final String cedula;
    private final String nombre;
    private final String email;
    private final String rol;

    public SesionModelo(String token, Instant expiraEn, String cedula, String nombre, String email, String rol) {
        this.token = token;
        this.expiraEn = expiraEn;
        this.cedula = cedula;
        this.nombre = nombre;
        this.email = email;
        this.rol = rol;
    }

    public String getToken() {
        return token;
    }

    public Instant getExpiraEn() {
        return expiraEn;
    }

    public String getCedula() {
        return cedula;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEmail() {
        return email;
    }

    public String getRol() {
        return rol;
    }

    public boolean isAdmin() {
        return ADMIN.equals(rol);
    }

    public boolean isCliente() {
        return CLIENTE.equals(rol);
    }
}
