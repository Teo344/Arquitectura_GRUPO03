package ec.edu.monster.controlador;

import ec.edu.monster.modelo.PartidoModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Bienvenida del usuario que inició sesión: saludo, accesos directos y los próximos partidos.
 * También cierra la sesión.
 *
 * @author Antonio Revilla
 */
@WebServlet(urlPatterns = {"/inicio", "/salir"})
public class InicioControlador extends ControladorBase {

    private static final int PROXIMOS = 3;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("/salir".equals(req.getServletPath())) {
            // Cerrar sesión cambia el estado: solo por POST
            redirigir("/inicio", req, resp);
            return;
        }
        tomarAviso(req);
        try {
            List<PartidoModelo> partidos = cliente(req).listarPartidos();
            req.setAttribute("proximos", partidos.subList(0, Math.min(PROXIMOS, partidos.size())));
            req.setAttribute("totalPartidos", partidos.size());
        } catch (RuntimeException ex) {
            if (volverAlLoginSiCaduco(ex, req, resp)) {
                return;
            }
            mostrarMensaje(req, mensajeDe(ex), true);
        }
        mostrar("inicio", req, resp);
    }

    /** Invalida el token en el servidor; aunque no responda, la sesión local termina. */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        ClienteRESTTicketPremium clienteRest = cliente(req);
        try {
            if (clienteRest != null) {
                clienteRest.cerrarSesion();
            }
        } catch (RuntimeException ignorada) {
            // La sesión local se descarta de todas formas
        }
        volverAlLogin("Sesión cerrada. ¡Gracias por usar TicketPremium!", false, req, resp);
    }
}
