package ec.edu.monster.controlador;

import ec.edu.monster.modelo.ErrorServicio;
import ec.edu.monster.modelo.MapaEstadio;
import ec.edu.monster.modelo.ZonaEstadio;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Mapa del estadio de un partido: el cliente elige sus asientos y los
 * reserva; el ADMIN ve además la factura, el cliente y el ocupante de cada
 * asiento vendido.
 *
 * @author Mateo Criollo
 */
@WebServlet("/asientos")
public class AsientosControlador extends ControladorBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String partido = parametro(req, "partido");
        if (partido.isEmpty()) {
            redirigir("/partidos", req, resp);
            return;
        }
        ClienteRESTTicketPremium rest = cliente(req);
        try {
            MapaEstadio mapa = rest.mapaEstadio(partido);
            req.setAttribute("mapa", mapa);
            req.setAttribute("zonas", ZonaEstadio.agrupar(mapa, rest.localidades(partido)));
        } catch (ErrorServicio ex) {
            if (manejar(ex, req, resp)) {
                return;
            }
        }
        mostrar("asientos", req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String partido = parametro(req, "partido");
        String[] elegidos = req.getParameterValues("asiento");
        if (elegidos == null || elegidos.length == 0) {
            avisar(req, "Elija al menos un asiento libre.", true);
            redirigir("/asientos?partido=" + partido, req, resp);
            return;
        }
        try {
            cliente(req).reservar(List.of(elegidos));
            avisar(req, elegidos.length + " asiento(s) reservados por 10 minutos.", false);
            redirigir("/carrito", req, resp);
        } catch (ErrorServicio ex) {
            if (ex.requiereNuevoLogin()) {
                manejar(ex, req, resp);
                return;
            }
            avisar(req, ex.mensajeCompleto(), true);
            redirigir("/asientos?partido=" + partido, req, resp);
        }
    }
}
