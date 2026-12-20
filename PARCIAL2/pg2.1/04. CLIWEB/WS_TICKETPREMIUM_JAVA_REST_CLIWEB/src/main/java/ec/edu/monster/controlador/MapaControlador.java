package ec.edu.monster.controlador;

import ec.edu.monster.modelo.EstadioModelo;
import ec.edu.monster.modelo.RutaModelo;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

/**
 * Mashup del mapa de estadios: los 16 estadios en OpenStreetMap (Leaflet) y la mejor ruta en auto
 * hasta uno de ellos (OSRM, la calcula el servidor). El punto de partida sale del GPS del
 * navegador, de un clic en el mapa, del aeropuerto de la ciudad o se escribe a mano.
 *
 * @author Antonio Revilla
 */
@WebServlet("/mapa")
public class MapaControlador extends ControladorBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String estadio = parametro(req, "estadio");
        String latitud = parametro(req, "lat").replace(',', '.');
        String longitud = parametro(req, "lon").replace(',', '.');
        try {
            List<EstadioModelo> estadios = cliente(req).listarEstadiosMapa();
            req.setAttribute("estadios", estadios);
            if (req.getParameter("calcular") != null) {
                if (estadio.isEmpty()) {
                    throw new IllegalArgumentException("Elige el estadio al que quieres llegar.");
                }
                RutaModelo ruta = cliente(req).calcularRutaEstadio(estadio, coordenada(latitud),
                        coordenada(longitud));
                req.setAttribute("ruta", ruta);
                Integer elegida = entero(req, "alternativa");
                req.setAttribute("alternativa", elegida == null || elegida < 0
                        || elegida >= ruta.getAlternativas().size() ? ruta.getIndiceMasRapida() : elegida);
            }
        } catch (IllegalArgumentException ex) {
            mostrarMensaje(req, ex.getMessage(), true);
        } catch (RuntimeException ex) {
            if (volverAlLoginSiCaduco(ex, req, resp)) {
                return;
            }
            mostrarMensaje(req, mensajeDe(ex), true);
        }
        req.setAttribute("estadio", estadio);
        req.setAttribute("latitud", latitud);
        req.setAttribute("longitud", longitud);
        mostrar("mapa", req, resp);
    }

    private static BigDecimal coordenada(String texto) {
        if (texto.isEmpty()) {
            throw new IllegalArgumentException("Indica desde dónde sales: usa tu ubicación, toca el mapa o elige el "
                    + "aeropuerto de la ciudad.");
        }
        try {
            return new BigDecimal(texto);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Escribe la latitud y la longitud como números, por ejemplo 19.4361.");
        }
    }
}
