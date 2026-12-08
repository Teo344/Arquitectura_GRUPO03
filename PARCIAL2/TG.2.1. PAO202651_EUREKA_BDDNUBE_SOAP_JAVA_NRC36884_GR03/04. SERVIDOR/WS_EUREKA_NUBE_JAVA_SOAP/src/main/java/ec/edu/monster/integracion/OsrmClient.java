package ec.edu.monster.integracion;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Ruta;
import ec.edu.monster.servicios.ExcepcionServicio;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Cliente del servidor público de OSRM (rutas en auto). OJO: OSRM pide longitud,latitud.
 * <pre>
 *   GET https://router.project-osrm.org/route/v1/driving/{lonO},{latO};{lonD},{latD}
 *       ?alternatives=true&amp;steps=true&amp;overview=simplified&amp;geometries=geojson
 * </pre>
 * La línea se pide simplificada (overview=simplified) para que la respuesta SOAP sea liviana. Las
 * maniobras se traducen al español ("Gira a la izquierda en Av. Amazonas"). Cualquier fallo es
 * EXT-002: el mapa y las agencias siguen funcionando aunque no haya ruta.
 *
 * @author carlo
 */
public class OsrmClient implements ProveedorRutas {

    private static final Logger LOG = Logger.getLogger(OsrmClient.class.getName());
    private static final String URL_BASE = "https://router.project-osrm.org/route/v1/driving/";

    private static final Map<String, String> GIROS = Map.of(
            "left", "a la izquierda", "right", "a la derecha", "slight left", "levemente a la izquierda",
            "slight right", "levemente a la derecha", "sharp left", "cerrado a la izquierda",
            "sharp right", "cerrado a la derecha", "straight", "recto", "uturn", "en U");

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final String urlBase;

    public OsrmClient() {
        this(URL_BASE);
    }

    /** Para pruebas: otra URL base (una que no responde simula la caída del servicio). */
    public OsrmClient(String urlBase) {
        this.urlBase = urlBase.endsWith("/") ? urlBase : urlBase + "/";
    }

    @Override
    public String nombre() {
        return "OSRM (router.project-osrm.org)";
    }

    @Override
    public List<Ruta.Alternativa> calcular(double latO, double lonO, double latD, double lonD)
            throws ExcepcionServicio {
        String url = String.format(Locale.US,
                "%s%.6f,%.6f;%.6f,%.6f?alternatives=true&steps=true&overview=simplified&geometries=geojson",
                urlBase, lonO, latO, lonD, latD);
        HttpRequest peticion = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(15)).GET().build();
        try {
            HttpResponse<String> respuesta = http.send(peticion, HttpResponse.BodyHandlers.ofString());
            JsonObject json = JsonParser.parseString(respuesta.body()).getAsJsonObject();
            if (respuesta.statusCode() != 200 || !"Ok".equals(json.get("code").getAsString())) {
                LOG.log(Level.WARNING, "OSRM respondió {0}: {1}", new Object[]{respuesta.statusCode(), json.get("code")});
                throw new ExcepcionServicio(CodigoError.EXT_002);
            }
            List<Ruta.Alternativa> alternativas = new ArrayList<>();
            for (JsonElement elemento : json.getAsJsonArray("routes")) {
                alternativas.add(alternativa(elemento.getAsJsonObject()));
            }
            if (alternativas.isEmpty()) {
                throw new ExcepcionServicio(CodigoError.EXT_002);
            }
            return alternativas;
        } catch (IOException | RuntimeException e) {
            LOG.log(Level.WARNING, "OSRM no disponible: {0}", e.toString());
            throw new ExcepcionServicio(CodigoError.EXT_002, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ExcepcionServicio(CodigoError.EXT_002, e);
        }
    }

    private static Ruta.Alternativa alternativa(JsonObject ruta) {
        List<Ruta.Punto> puntos = new ArrayList<>();
        for (JsonElement coordenada : ruta.getAsJsonObject("geometry").getAsJsonArray("coordinates")) {
            JsonArray par = coordenada.getAsJsonArray();
            puntos.add(new Ruta.Punto(par.get(1).getAsDouble(), par.get(0).getAsDouble()));
        }
        List<Ruta.Paso> pasos = new ArrayList<>();
        for (JsonElement tramo : ruta.getAsJsonArray("legs")) {
            for (JsonElement paso : tramo.getAsJsonObject().getAsJsonArray("steps")) {
                JsonObject p = paso.getAsJsonObject();
                pasos.add(new Ruta.Paso(instruccion(p), p.get("distance").getAsDouble()));
            }
        }
        return new Ruta.Alternativa(ruta.get("distance").getAsDouble(), ruta.get("duration").getAsDouble(),
                puntos, pasos);
    }

    /** "turn" + "left" + "Av. Amazonas" -> "Gira a la izquierda en Av. Amazonas". */
    static String instruccion(JsonObject paso) {
        JsonObject maniobra = paso.getAsJsonObject("maneuver");
        String tipo = maniobra.has("type") ? maniobra.get("type").getAsString() : "";
        String modificador = maniobra.has("modifier") ? maniobra.get("modifier").getAsString() : "";
        String via = paso.has("name") ? paso.get("name").getAsString() : "";
        String giro = GIROS.getOrDefault(modificador, "");
        String texto = switch (tipo) {
            case "depart" -> "Sal" + (giro.isEmpty() ? "" : " " + giro);
            case "arrive" -> "Llegaste a la agencia";
            case "roundabout", "rotary" -> "En la redondel, toma la salida"
                    + (maniobra.has("exit") ? " " + maniobra.get("exit").getAsInt() : "");
            case "merge" -> "Incorpórate" + (giro.isEmpty() ? "" : " " + giro);
            case "fork" -> "En la bifurcación, mantente" + (giro.isEmpty() ? "" : " " + giro);
            case "continue", "new name" -> "Continúa" + (giro.isEmpty() ? "" : " " + giro);
            case "end of road" -> "Al final de la vía, gira" + (giro.isEmpty() ? "" : " " + giro);
            default -> "Gira" + (giro.isEmpty() ? "" : " " + giro);
        };
        return via.isBlank() || "arrive".equals(tipo) ? texto : texto + " en " + via;
    }
}
