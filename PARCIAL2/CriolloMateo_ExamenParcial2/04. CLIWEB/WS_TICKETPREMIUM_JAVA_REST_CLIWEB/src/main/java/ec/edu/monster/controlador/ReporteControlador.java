package ec.edu.monster.controlador;

import ec.edu.monster.modelo.ErrorServicio;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Reporte "Resumen de Ventas de un Partido" (solo ADMIN).
 *
 * @author Mateo Criollo
 */
@WebServlet("/reporte")
public class ReporteControlador extends ControladorBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ClienteRESTTicketPremium rest = cliente(req);
        String partido = parametro(req, "partido");
        try {
            req.setAttribute("partidos", rest.partidosDisponibles());
            if (!partido.isEmpty()) {
                req.setAttribute("reporte", rest.reporteVentas(partido));
            }
        } catch (ErrorServicio ex) {
            if (manejar(ex, req, resp)) {
                return;
            }
        }
        mostrar("reporte", req, resp);
    }
}
