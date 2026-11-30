package ec.edu.monster.controller;

import com.google.gson.Gson;
import ec.edu.monster.model.AgenciaJson;
import ec.edu.monster.service.AgenciaService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servicio REST de agencias: GET /api/agencias → JSON. Dueña: Persona B.
 *
 * <ul>
 *   <li>Solo agencias activas y con coordenadas válidas (las reglas están en AgenciaService).</li>
 *   <li>Devuelve un DTO, no la entidad: no expone id, estado ni fecha_registro.</li>
 *   <li>Sin sesión, FiltroSesion ya responde 401 en JSON (aquí no se revisa).</li>
 *   <li>Si falla, 500 con un mensaje genérico, sin trazas.</li>
 * </ul>
 */
@WebServlet("/api/agencias")
public class AgenciaApiServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(AgenciaApiServlet.class.getName());
    private static final Gson GSON = new Gson();

    private final AgenciaService servicio = new AgenciaService();

    private record ErrorJson(String error) {
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json; charset=UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        String cuerpo;
        try {
            List<AgenciaJson> agencias = servicio.obtenerAgenciasDisponibles().stream().map(AgenciaJson::de).toList();
            cuerpo = GSON.toJson(agencias);
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "No se pudieron consultar las agencias", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            cuerpo = GSON.toJson(new ErrorJson("No fue posible consultar las agencias"));
        }
        resp.getWriter().write(cuerpo);
    }
}
