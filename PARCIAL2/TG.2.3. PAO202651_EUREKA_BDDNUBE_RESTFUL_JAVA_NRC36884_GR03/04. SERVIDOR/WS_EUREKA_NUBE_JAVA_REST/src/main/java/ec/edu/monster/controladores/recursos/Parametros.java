package ec.edu.monster.controladores.recursos;

import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.seguridad.ManejadorAutenticacion;
import ec.edu.monster.seguridad.Sesion;
import ec.edu.monster.servicios.ExcepcionServicio;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;

/**
 * Utilidades de los recursos. Los números de la ruta y de la query llegan como texto: si JAX-RS los
 * convirtiera, un valor mal escrito daría 404 en vez de DATA-001. Aquí un texto vacío pasa como
 * null (el núcleo decide si falta) y uno que no es número responde DATA-001.
 *
 * @author carlo
 */
final class Parametros {

    private Parametros() {
    }

    /** Sesión que dejó ManejadorAutenticacion en la petición. */
    static Sesion sesion(HttpServletRequest peticion) {
        return (Sesion) peticion.getAttribute(ManejadorAutenticacion.PROPIEDAD_SESION);
    }

    static BigDecimal decimal(String texto) throws ExcepcionServicio {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(texto.trim());
        } catch (NumberFormatException e) {
            throw new ExcepcionServicio(CodigoError.DATA_001);
        }
    }

    static Long entero(String texto) throws ExcepcionServicio {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(texto.trim());
        } catch (NumberFormatException e) {
            throw new ExcepcionServicio(CodigoError.DATA_001);
        }
    }
}
