package ec.edu.monster.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.io.Serializable;

/**
 * CONTRATO DE SESIÓN compartido por los tres módulos. Se guarda en la HttpSession con el
 * nombre {@link #ATRIBUTO} ("usuario") al iniciar sesión (login real de la Persona A o
 * /dev/login mientras tanto). Los demás módulos solo lo LEEN:
 *
 * <pre>
 *   SesionUsuario usuario = SesionUsuario.de(req);      // nunca null detrás de FiltroSesion
 *   String cliente = usuario.getCodigoCliente();          // chr_cliecodigo, p. ej. "00005"
 * </pre>
 *
 * En las JSP: ${usuario.nombre}, ${usuario.codigoCliente}, ${usuario.admin}.
 * No cambiar los nombres de estos métodos sin avisar al grupo.
 */
public final class SesionUsuario implements Serializable {

    public static final String ATRIBUTO = "usuario";
    public static final String ROL_CLIENTE = "CLIENTE";
    public static final String ROL_ADMIN = "ADMIN";

    private final String codigoCliente;
    private final String nombre;
    private final String rol;

    public SesionUsuario(String codigoCliente, String nombre, String rol) {
        this.codigoCliente = codigoCliente;
        this.nombre = nombre;
        this.rol = rol == null ? ROL_CLIENTE : rol;
    }

    /** El usuario de la sesión o null si no hay sesión iniciada. */
    public static SesionUsuario de(HttpServletRequest req) {
        HttpSession sesion = req.getSession(false);
        return sesion == null ? null : (SesionUsuario) sesion.getAttribute(ATRIBUTO);
    }

    /**
     * Inicia la sesión: cambia el id de sesión (evita fijación de sesión) y guarda el usuario.
     * Lo usan el login real y /dev/login.
     */
    public static void iniciar(HttpServletRequest req, SesionUsuario usuario) {
        req.getSession(true);
        req.changeSessionId();
        req.getSession().setAttribute(ATRIBUTO, usuario);
    }

    /** chr_cliecodigo del cliente que inició sesión (CHAR(5), p. ej. "00005"). */
    public String getCodigoCliente() {
        return codigoCliente;
    }

    public String getNombre() {
        return nombre;
    }

    /** CLIENTE o ADMIN. */
    public String getRol() {
        return rol;
    }

    public boolean isAdmin() {
        return ROL_ADMIN.equals(rol);
    }
}
