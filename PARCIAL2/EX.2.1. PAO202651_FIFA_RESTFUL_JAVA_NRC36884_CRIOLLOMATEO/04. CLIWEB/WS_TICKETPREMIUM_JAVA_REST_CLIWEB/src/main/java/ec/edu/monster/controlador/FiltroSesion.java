package ec.edu.monster.controlador;

import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Las pantallas con sesión redirigen al login si no se ha iniciado; las de
 * administración devuelven 403 a un CLIENTE. No se guardan en la caché, así
 * después de salir el botón Atrás no muestra compras.
 *
 * @author Mateo Criollo
 */
@WebFilter({"/asientos", "/carrito", "/compras", "/factura", "/qr", "/admin", "/reporte", "/salir"})
public class FiltroSesion extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain cadena)
            throws IOException, ServletException {
        ClienteRESTTicketPremium cliente = ControladorBase.cliente(req);
        if (cliente == null || cliente.getSesion() == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        String ruta = req.getServletPath();
        if ((ruta.equals("/admin") || ruta.equals("/reporte")) && !cliente.getSesion().esAdmin()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Solo para administradores");
            return;
        }
        resp.setHeader("Cache-Control", "no-store");
        cadena.doFilter(req, resp);
    }
}
