package ec.edu.monster.controlador;

import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Las pantallas que requieren sesión redirigen al login si el usuario no ha iniciado sesión, y
 * las de administración vuelven al inicio si el rol no es ADMIN (el servidor también lo rechaza
 * con AUTH-005). Tampoco se guardan en la caché del navegador: después de salir, el botón Atrás
 * no vuelve a mostrar compras.
 *
 * @author Antonio Revilla
 */
@WebFilter({"/inicio", "/salir", "/partidos", "/asientos", "/carrito", "/pago", "/PagoQR/*", "/compras", "/compras/*", "/mapa",
    "/conversion",
    "/admin", "/admin/*"})
public class FiltroSesion extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain cadena)
            throws IOException, ServletException {
        HttpSession sesion = req.getSession(false);
        ClienteRESTTicketPremium clienteRest = sesion == null ? null
                : (ClienteRESTTicketPremium) sesion.getAttribute(ControladorBase.ATRIBUTO_CLIENTE);
        if (clienteRest == null || clienteRest.getSesion() == null) {
            if ("/PagoQR".equals(req.getServletPath()) && req.getPathInfo() != null
                    && req.getPathInfo().matches("/[0-9A-Za-z_-]{1,64}") && "GET".equals(req.getMethod())) {
                // Escanearon un código con la cámara del celular: después del login vuelven al cobro
                req.getSession().setAttribute(ControladorBase.ATRIBUTO_DESTINO, "/PagoQR" + req.getPathInfo());
            }
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if (req.getServletPath().startsWith("/admin") && !clienteRest.getSesion().isAdmin()) {
            ControladorBase.avisar(req, "Solo el administrador tiene acceso a esa opción.", true);
            resp.sendRedirect(req.getContextPath() + "/inicio");
            return;
        }
        resp.setHeader("Cache-Control", "no-store");
        cadena.doFilter(req, resp);
    }
}
