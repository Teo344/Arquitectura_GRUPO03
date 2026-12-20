package ec.edu.monster.controlador;

import ec.edu.monster.modelo.PartidoModelo;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Selección de Partidos (funcionalidad 1): los partidos disponibles que el servidor obtiene de la
 * FIFA, agrupados por día.
 *
 * @author Antonio Revilla
 */
@WebServlet("/partidos")
public class PartidoControlador extends ControladorBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        tomarAviso(req);
        try {
            List<PartidoModelo> partidos = cliente(req).listarPartidos();
            Map<String, List<PartidoModelo>> porDia = new LinkedHashMap<>();
            for (PartidoModelo partido : partidos) {
                porDia.computeIfAbsent(partido.getDia(), d -> new ArrayList<>()).add(partido);
            }
            req.setAttribute("totalPartidos", partidos.size());
            req.setAttribute("porDia", porDia);
        } catch (RuntimeException ex) {
            if (volverAlLoginSiCaduco(ex, req, resp)) {
                return;
            }
            mostrarMensaje(req, mensajeDe(ex), true);
        }
        mostrar("partidos", req, resp);
    }
}
