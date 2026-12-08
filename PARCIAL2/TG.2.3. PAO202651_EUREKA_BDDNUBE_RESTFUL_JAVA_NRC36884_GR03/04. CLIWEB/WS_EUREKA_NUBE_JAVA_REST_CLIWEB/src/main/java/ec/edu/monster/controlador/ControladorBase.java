package ec.edu.monster.controlador;

import ec.edu.monster.modelo.ErrorServicioModelo;
import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.ClienteRESTEureka;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Comportamiento común de los controladores: mensajes con el código de error del servidor,
 * avisos que sobreviven a una redirección y regreso al login cuando el token caduca. La llamada
 * REST se hace dentro de la petición, así que no hacen falta hilos: el navegador muestra la espera.
 */
public abstract class ControladorBase extends HttpServlet {

    /** El ClienteRESTEureka de la sesión: su transporte HTTP y la SesionModelo del usuario. */
    public static final String ATRIBUTO_CLIENTE = "clienteWs";
    private static final String ATRIBUTO_AVISO = "aviso";
    private static final String CARPETA_VISTAS = "/WEB-INF/vista/";

    /** Mensaje que sobrevive a una redirección (Post/Redirect/Get) y se muestra una sola vez. */
    private record Aviso(String texto, boolean esError) {
    }

    protected static ClienteRESTEureka cliente(HttpServletRequest req) {
        HttpSession sesion = req.getSession(false);
        return sesion == null ? null : (ClienteRESTEureka) sesion.getAttribute(ATRIBUTO_CLIENTE);
    }

    /** Sesión del usuario autenticado (FiltroSesion garantiza que existe en las pantallas protegidas). */
    protected static SesionModelo sesionActiva(HttpServletRequest req) {
        ClienteRESTEureka clienteWs = cliente(req);
        return clienteWs == null ? null : clienteWs.getSesion();
    }

    protected void mostrar(String vista, HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // Todas las vistas usan la sesión para el saludo y el menú según el rol
        req.setAttribute("sesion", sesionActiva(req));
        req.getRequestDispatcher(CARPETA_VISTAS + vista + ".jsp").forward(req, resp);
    }

    protected void redirigir(String ruta, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.sendRedirect(req.getContextPath() + ruta);
    }

    /** Mensaje para la vista de esta misma petición. */
    protected static void mostrarMensaje(HttpServletRequest req, String texto, boolean esError) {
        req.setAttribute("mensaje", texto);
        req.setAttribute("mensajeError", esError);
    }

    /** Mensaje para la vista de la siguiente petición (después de una redirección). */
    protected static void avisar(HttpServletRequest req, String texto, boolean esError) {
        req.getSession().setAttribute(ATRIBUTO_AVISO, new Aviso(texto, esError));
    }

    /** Pasa a la vista el aviso pendiente de la petición anterior. */
    protected static void tomarAviso(HttpServletRequest req) {
        HttpSession sesion = req.getSession(false);
        if (sesion != null && sesion.getAttribute(ATRIBUTO_AVISO) instanceof Aviso aviso) {
            sesion.removeAttribute(ATRIBUTO_AVISO);
            mostrarMensaje(req, aviso.texto(), aviso.esError());
        }
    }

    /** Termina la sesión web y vuelve al login con un mensaje (sesión cerrada o caducada). */
    protected void volverAlLogin(String mensaje, boolean esError, HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        HttpSession sesion = req.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
        avisar(req, mensaje, esError);
        redirigir("/login", req, resp);
    }

    /**
     * Si el error es AUTH-003 (token caducado o inválido) termina la sesión, vuelve al login y
     * devuelve true; si no, devuelve false para que el controlador muestre el mensaje.
     */
    protected boolean volverAlLoginSiCaduco(Throwable error, HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        if (requiereNuevoLogin(error)) {
            volverAlLogin(mensajeDe(error) + ". Inicia sesión nuevamente.", true, req, resp);
            return true;
        }
        return false;
    }

    /** AUTH-003: el token ya no es válido y hay que volver a iniciar sesión. */
    protected static boolean requiereNuevoLogin(Throwable error) {
        return error instanceof ErrorServicioModelo servicio && servicio.requiereNuevoLogin();
    }

    /** Error enviado por el servidor (con código), no una falla de comunicación. */
    protected static boolean esErrorDelServidor(Throwable error) {
        return error instanceof ErrorServicioModelo servicio && servicio.getCodigo() != null;
    }

    /** Mensaje para el usuario con el código de error cuando el servidor lo envía. */
    protected static String mensajeDe(Throwable error) {
        String mensaje = error == null ? null : error.getMessage();
        if (mensaje == null || mensaje.isBlank()) {
            mensaje = "No se pudo completar la operación.";
        }
        if (error instanceof ErrorServicioModelo servicio && servicio.getCodigo() != null) {
            return mensaje + " (" + servicio.getCodigo() + ")";
        }
        return mensaje;
    }

    /** Valor de un parámetro sin espacios a los lados ("" si no llegó). */
    protected static String parametro(HttpServletRequest req, String nombre) {
        String valor = req.getParameter(nombre);
        return valor == null ? "" : valor.trim();
    }
}
