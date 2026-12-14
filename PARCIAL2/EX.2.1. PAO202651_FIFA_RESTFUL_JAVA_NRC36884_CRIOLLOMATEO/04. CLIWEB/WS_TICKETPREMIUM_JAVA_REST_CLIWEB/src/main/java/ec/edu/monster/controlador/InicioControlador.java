package ec.edu.monster.controlador;

import com.google.gson.Gson;
import ec.edu.monster.modelo.ErrorServicio;
import ec.edu.monster.modelo.Estadio;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Página de inicio (pública): portada del Mundial, cifras y el mapa de
 * estadios sobre OpenStreetMap (mashup).
 *
 * @author Mateo Criollo
 */
@WebServlet("/inicio")
public class InicioControlador extends ControladorBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ClienteRESTTicketPremium rest = cliente(req) != null ? cliente(req) : new ClienteRESTTicketPremium();
        try {
            List<Estadio> estadios = rest.estadios();
            req.setAttribute("estadios", estadios);
            req.setAttribute("estadiosJson", new Gson().toJson(estadios));
            req.setAttribute("totalPartidos", rest.partidosDisponibles().size());
        } catch (ErrorServicio ex) {
            mensaje(req, ex.mensajeCompleto(), true);
        }
        mostrar("inicio", req, resp);
    }
}
