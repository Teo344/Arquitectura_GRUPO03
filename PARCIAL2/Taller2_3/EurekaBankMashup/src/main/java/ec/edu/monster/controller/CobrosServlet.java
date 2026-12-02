package ec.edu.monster.controller;

import ec.edu.monster.model.Establecimiento;
import ec.edu.monster.service.CobrosService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Cobros recibidos por QR.
 * <ul>
 *   <li>/comercio/cobros: el cliente dueño del comercio ve los cobros de SUS establecimientos.</li>
 *   <li>/admin/cobros: el administrador ve los de todos (FiltroSesion exige rol ADMIN en /admin/*).</li>
 * </ul>
 * Filtros por GET: ?establecimiento=&lt;id&gt;&amp;desde=yyyy-MM-dd&amp;hasta=yyyy-MM-dd. Un id de
 * establecimiento que no pertenece al usuario se ignora (nunca muestra cobros ajenos).
 */
@WebServlet({"/comercio/cobros", "/admin/cobros"})
public class CobrosServlet extends ControladorNucleo {

    private final CobrosService servicio = new CobrosService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        boolean vistaAdmin = "/admin/cobros".equals(req.getServletPath());
        try {
            List<Establecimiento> permitidos = vistaAdmin ? servicio.todos()
                    : servicio.establecimientosDe(usuario(req).getCodigoCliente());
            Long elegido = idPermitido(req.getParameter("establecimiento"), permitidos);
            LocalDate desde = fecha(req, "desde");
            LocalDate hasta = fecha(req, "hasta");
            if (desde != null && hasta != null && desde.isAfter(hasta)) {
                mostrarMensaje(req, "La fecha \"desde\" es posterior a \"hasta\": se intercambiaron.", false);
                LocalDate cambio = desde;
                desde = hasta;
                hasta = cambio;
            }
            req.setAttribute("establecimientos", permitidos);
            req.setAttribute("elegido", elegido);
            req.setAttribute("desde", desde);
            req.setAttribute("hasta", hasta);
            req.setAttribute("resumen", servicio.cobros(permitidos, elegido, desde, hasta));
        } catch (RuntimeException e) {
            mostrarMensaje(req, mensajeDeError(e), true);
        }
        req.setAttribute("vistaAdmin", vistaAdmin);
        req.setAttribute("rutaCobros", req.getServletPath());
        mostrar("cobros", req, resp);
    }

    private static Long idPermitido(String texto, List<Establecimiento> permitidos) {
        if (texto == null || !texto.matches("\\d{1,9}")) {
            return null;
        }
        Long id = Long.valueOf(texto);
        return permitidos.stream().anyMatch(e -> e.getId().equals(id)) ? id : null;
    }

    private static LocalDate fecha(HttpServletRequest req, String nombre) {
        String texto = req.getParameter(nombre);
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(texto.trim());
        } catch (DateTimeParseException e) {
            mostrarMensaje(req, "La fecha \"" + nombre + "\" no es válida y se ignoró.", true);
            return null;
        }
    }
}
