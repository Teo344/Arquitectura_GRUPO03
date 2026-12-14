package ec.edu.monster.seguridad;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Lee la sesión que ManejadorAutenticacion dejó en la petición.
 *
 * @author Mateo Criollo
 */
public final class Sesiones {

    private Sesiones() {
    }

    public static Sesion de(HttpServletRequest peticion) {
        return (Sesion) peticion.getAttribute(ManejadorAutenticacion.PROPIEDAD_SESION);
    }
}
