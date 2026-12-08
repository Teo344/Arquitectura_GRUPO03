package ec.edu.monster.controlador;

import ec.edu.monster.modelo.AgenciaModelo;
import ec.edu.monster.modelo.RutaModelo;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

/**
 * Agencias activas (RF-11) y ruta hasta una agencia (RF-12), para los dos roles. La ruta la
 * calcula el servidor con OSRM (alternativas, la más rápida, la más corta y los pasos en
 * español); el navegador solo dibuja en el mapa Leaflet la línea que devuelve el servidor, nunca
 * llama a OSRM. El origen sale del GPS del navegador, de un clic en el mapa, de un punto conocido
 * de Quito o se escribe a mano. Es una consulta: GET /agencias?agencia=AGE001&amp;lat=..&amp;lon=..
 */
@WebServlet("/agencias")
public class AgenciaControlador extends ControladorBase {

    /** Puntos conocidos de Quito (los mismos de la consola): nombre, latitud y longitud. */
    static final List<String[]> PUNTOS_QUITO = List.of(
            new String[]{"Parque La Carolina", "-0.1807", "-78.4844"},
            new String[]{"Centro Histórico (Plaza Grande)", "-0.2201", "-78.5123"},
            new String[]{"Universidad Central del Ecuador", "-0.1996", "-78.5048"},
            new String[]{"Quicentro Sur", "-0.2843", "-78.5432"},
            new String[]{"Cumbayá (parque central)", "-0.2006", "-78.4317"});

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String agencia = parametro(req, "agencia").toUpperCase(Locale.ROOT);
        String latitud = parametro(req, "lat").replace(',', '.');
        String longitud = parametro(req, "lon").replace(',', '.');

        // Sin coordenadas escritas, se toma el punto conocido elegido en la lista
        String punto = parametro(req, "punto");
        if (latitud.isEmpty() && longitud.isEmpty() && punto.matches("\\d")) {
            int indice = Integer.parseInt(punto);
            if (indice < PUNTOS_QUITO.size()) {
                latitud = PUNTOS_QUITO.get(indice)[1];
                longitud = PUNTOS_QUITO.get(indice)[2];
            }
        }

        try {
            List<AgenciaModelo> agencias = cliente(req).listarAgencias();
            req.setAttribute("agencias", agencias);
            if (req.getParameter("agencia") != null) {
                RutaModelo ruta = calcularRuta(req, agencia, latitud, longitud);
                req.setAttribute("ruta", ruta);
                req.setAttribute("alternativa", alternativaElegida(req, ruta));
            }
        } catch (IllegalArgumentException ex) {
            mostrarMensaje(req, ex.getMessage(), true);
        } catch (RuntimeException ex) {
            if (volverAlLoginSiCaduco(ex, req, resp)) {
                return;
            }
            mostrarMensaje(req, mensajeDe(ex), true);
        }

        req.setAttribute("agencia", agencia);
        req.setAttribute("latitud", latitud);
        req.setAttribute("longitud", longitud);
        req.setAttribute("puntos", PUNTOS_QUITO);
        mostrar("agencias", req, resp);
    }

    private static RutaModelo calcularRuta(HttpServletRequest req, String agencia, String latitud, String longitud) {
        if (agencia.isEmpty()) {
            throw new IllegalArgumentException("Elige la agencia de destino.");
        }
        BigDecimal lat = coordenada(latitud, "la latitud");
        BigDecimal lon = coordenada(longitud, "la longitud");
        if (lat.abs().compareTo(BigDecimal.valueOf(90)) > 0 || lon.abs().compareTo(BigDecimal.valueOf(180)) > 0) {
            throw new IllegalArgumentException("La latitud debe estar entre -90 y 90, y la longitud entre -180 y 180.");
        }
        return cliente(req).calcularRuta(agencia, lat, lon);
    }

    private static BigDecimal coordenada(String texto, String nombre) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("Indica tu ubicación: usa el GPS, haz clic en el mapa, elige un punto "
                    + "conocido o escribe la latitud y la longitud.");
        }
        try {
            return new BigDecimal(texto.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Escribe " + nombre + " como número decimal, por ejemplo -0.1807.");
        }
    }

    /** Alternativa que se muestra: la elegida, o la más rápida si no se eligió ninguna. */
    private static int alternativaElegida(HttpServletRequest req, RutaModelo ruta) {
        String texto = parametro(req, "alternativa");
        if (texto.matches("\\d{1,2}") && Integer.parseInt(texto) < ruta.getAlternativas().size()) {
            return Integer.parseInt(texto);
        }
        return ruta.getIndiceMasRapida();
    }
}
