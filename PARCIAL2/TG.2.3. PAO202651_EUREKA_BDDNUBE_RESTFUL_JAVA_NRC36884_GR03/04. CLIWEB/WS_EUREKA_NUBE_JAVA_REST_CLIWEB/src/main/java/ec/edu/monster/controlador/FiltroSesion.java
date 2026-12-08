package ec.edu.monster.controlador;

import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.ClienteRESTEureka;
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
 * las de un solo rol vuelven al menú si el rol no corresponde (el servidor también lo rechaza con
 * AUTH-005). Tampoco se guardan en la caché del navegador: después de salir, el botón Atrás no
 * vuelve a mostrar saldos.
 */
@WebFilter({"/menu", "/salir", "/consultas", "/mis-cuentas", "/transacciones", "/transacciones/*",
    "/conversion", "/agencias", "/comercios", "/comercios/*", "/pagos", "/pagos/*", "/cobros"})
public class FiltroSesion extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain cadena)
            throws IOException, ServletException {
        HttpSession sesion = req.getSession(false);
        ClienteRESTEureka clienteWs = sesion == null ? null
                : (ClienteRESTEureka) sesion.getAttribute(ControladorBase.ATRIBUTO_CLIENTE);
        if (clienteWs == null || clienteWs.getSesion() == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if (!rolPermitido(req.getServletPath(), clienteWs.getSesion())) {
            ControladorBase.avisar(req, "Tu tipo de usuario no tiene acceso a esa opción.", true);
            resp.sendRedirect(req.getContextPath() + "/menu");
            return;
        }
        resp.setHeader("Cache-Control", "no-store");
        cadena.doFilter(req, resp);
    }

    /** Comercios y QR son del cajero; mis cuentas y pagos con QR, del cliente. */
    private static boolean rolPermitido(String ruta, SesionModelo sesion) {
        if (ruta.startsWith("/comercios")) {
            return sesion.isCajero();
        }
        if (ruta.equals("/mis-cuentas") || ruta.startsWith("/pagos")) {
            return sesion.isCliente();
        }
        return true;
    }
}
