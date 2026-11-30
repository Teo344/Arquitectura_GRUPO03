package ec.edu.monster.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Base de TODOS los servlets con vista (extender esta clase en vez de HttpServlet).
 *
 * <ul>
 *   <li>{@code mostrar("conversion", req, resp)} abre /WEB-INF/views/conversion.jsp
 *       (los nombres de vista son los del taller: dashboard, conversion, agencias, pago-qr...).</li>
 *   <li>Post/Redirect/Get: después de un POST que cambia datos, {@code avisar(...)} +
 *       {@code redirigir("/ruta", ...)}; el aviso se muestra una sola vez en la siguiente vista
 *       (en la JSP: {@code <t:alerta texto="${mensaje}" error="${mensajeError}"/>}).</li>
 * </ul>
 */
public abstract class ControladorBase extends HttpServlet {

    private static final String ATRIBUTO_AVISO = "aviso";
    private static final String CARPETA_VISTAS = "/WEB-INF/views/";

    private record Aviso(String texto, boolean esError) implements java.io.Serializable {
    }

    protected static SesionUsuario usuario(HttpServletRequest req) {
        return SesionUsuario.de(req);
    }

    /** Muestra la vista; antes pasa a la petición el aviso pendiente (si lo hay). */
    protected void mostrar(String vista, HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        tomarAviso(req);
        req.getRequestDispatcher(CARPETA_VISTAS + vista + ".jsp").forward(req, resp);
    }

    protected void redirigir(String ruta, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.sendRedirect(req.getContextPath() + ruta);
    }

    /** Mensaje para la vista que se muestra en ESTA petición (sin redirección). */
    protected static void mostrarMensaje(HttpServletRequest req, String texto, boolean esError) {
        req.setAttribute("mensaje", texto);
        req.setAttribute("mensajeError", esError);
    }

    /** Mensaje que sobrevive a una redirección y se muestra una sola vez. */
    protected static void avisar(HttpServletRequest req, String texto, boolean esError) {
        req.getSession().setAttribute(ATRIBUTO_AVISO, new Aviso(texto, esError));
    }

    private static void tomarAviso(HttpServletRequest req) {
        HttpSession sesion = req.getSession(false);
        if (sesion != null && sesion.getAttribute(ATRIBUTO_AVISO) instanceof Aviso aviso) {
            sesion.removeAttribute(ATRIBUTO_AVISO);
            mostrarMensaje(req, aviso.texto(), aviso.esError());
        }
    }

    /** Texto de la excepción para mostrar al usuario (sin trazas ni datos internos). */
    protected static String mensajeDe(Throwable error) {
        String mensaje = error == null ? null : error.getMessage();
        return mensaje == null || mensaje.isBlank() ? "No se pudo completar la operación." : mensaje;
    }
}
