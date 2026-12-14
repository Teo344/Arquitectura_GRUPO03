package ec.edu.monster.controlador;

import ec.edu.monster.modelo.ErrorServicio;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.Formato;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Comportamiento común de los controladores: el cliente REST de la sesión,
 * avisos que sobreviven a una redirección (Post/Redirect/Get) y regreso al
 * login cuando el token vence.
 *
 * @author Mateo Criollo
 */
public abstract class ControladorBase extends HttpServlet {

    public static final String ATRIBUTO_CLIENTE = "clienteRest";

    private record Aviso(String texto, boolean esError) {
    }

    protected static ClienteRESTTicketPremium cliente(HttpServletRequest req) {
        HttpSession sesion = req.getSession(false);
        return sesion == null ? null : (ClienteRESTTicketPremium) sesion.getAttribute(ATRIBUTO_CLIENTE);
    }

    protected void mostrar(String vista, HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession sesion = req.getSession(false);
        if (sesion != null && sesion.getAttribute("aviso") instanceof Aviso aviso) {
            sesion.removeAttribute("aviso");
            mensaje(req, aviso.texto(), aviso.esError());
        }
        req.setAttribute("Formato", Formato.INSTANCIA);
        req.getRequestDispatcher("/WEB-INF/vista/" + vista + ".jsp").forward(req, resp);
    }

    protected void redirigir(String ruta, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.sendRedirect(req.getContextPath() + ruta);
    }

    protected static void mensaje(HttpServletRequest req, String texto, boolean esError) {
        req.setAttribute("mensaje", texto);
        req.setAttribute("mensajeError", esError);
    }

    /** Mensaje para la siguiente pantalla (después de redirigir). */
    protected static void avisar(HttpServletRequest req, String texto, boolean esError) {
        req.getSession().setAttribute("aviso", new Aviso(texto, esError));
    }

    /**
     * Muestra el error en la pantalla; si el token venció, cierra la sesión web
     * y vuelve al login. Devuelve true si redirigió.
     */
    protected boolean manejar(ErrorServicio error, HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        if (error.requiereNuevoLogin()) {
            req.getSession().invalidate();
            avisar(req, "Su sesión venció; inicie sesión otra vez.", true);
            redirigir("/login", req, resp);
            return true;
        }
        mensaje(req, error.mensajeCompleto(), true);
        return false;
    }

    protected static String parametro(HttpServletRequest req, String nombre) {
        String valor = req.getParameter(nombre);
        return valor == null ? "" : valor.trim();
    }
}
