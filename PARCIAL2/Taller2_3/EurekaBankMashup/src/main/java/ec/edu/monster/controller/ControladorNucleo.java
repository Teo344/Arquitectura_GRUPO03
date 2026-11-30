package ec.edu.monster.controller;

import ec.edu.monster.service.CodigoError;
import ec.edu.monster.service.OperacionRechazadaException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Base de los servlets del núcleo bancario (Persona A). Traduce las excepciones a mensajes:
 * una regla de negocio se muestra con su código (MOV-002...); cualquier otro error se registra
 * en el log del servidor y el usuario solo ve SYS-001, sin trazas ni datos internos.
 */
public abstract class ControladorNucleo extends ControladorBase {

    private static final Logger LOG = Logger.getLogger(ControladorNucleo.class.getName());

    protected static String mensajeDeError(RuntimeException error) {
        if (error instanceof OperacionRechazadaException rechazo) {
            return rechazo.mensajeParaUsuario();
        }
        LOG.log(Level.SEVERE, "Error no controlado en el núcleo bancario", error);
        return CodigoError.SYS_001.getMensaje() + " (" + CodigoError.SYS_001.getCodigo() + ")";
    }

    /** Lee y borra un atributo de la sesión (datos de un solo uso después de una redirección). */
    @SuppressWarnings("unchecked")
    protected static <T> T tomarDeSesion(HttpServletRequest req, String nombre) {
        HttpSession sesion = req.getSession(false);
        if (sesion == null) {
            return null;
        }
        synchronized (sesion.getId().intern()) {
            Object valor = sesion.getAttribute(nombre);
            sesion.removeAttribute(nombre);
            return (T) valor;
        }
    }
}
