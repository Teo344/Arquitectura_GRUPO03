package ec.edu.monster.controlador;

import ec.edu.monster.modelo.ErrorServicio;
import ec.edu.monster.modelo.PartidoDisponible;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

/**
 * Partidos disponibles (Federación), con búsqueda por equipo, estadio o ciudad.
 *
 * @author Mateo Criollo
 */
@WebServlet("/partidos")
public class PartidosControlador extends ControladorBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ClienteRESTTicketPremium rest = cliente(req) != null ? cliente(req) : new ClienteRESTTicketPremium();
        String filtro = parametro(req, "q").toLowerCase(Locale.ROOT);
        try {
            List<PartidoDisponible> partidos = rest.partidosDisponibles().stream()
                    .filter(p -> filtro.isEmpty() || (p.titulo() + " " + p.estadio() + " " + p.ciudad())
                    .toLowerCase(Locale.ROOT).contains(filtro))
                    .toList();
            req.setAttribute("partidos", partidos);
        } catch (ErrorServicio ex) {
            mensaje(req, ex.mensajeCompleto(), true);
        }
        mostrar("partidos", req, resp);
    }
}
