package ec.edu.monster.integracion;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.vista.AlternativaRutaDto;
import ec.edu.monster.vista.PasoRutaDto;
import ec.edu.monster.vista.PuntoRutaDto;
import java.io.IOException;
import java.math.BigDecimal;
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
 * Cliente del servidor público de OSRM (rutas en auto). OJO: OSRM pide longitud,latitud. Las
 * maniobras se traducen al español. Cualquier fallo es EXT-004.
 *
 * @author carlo
 */
public class OsrmClient {

    public static final String PROVEEDOR = "OSRM (router.project-osrm.org)";
    private static final Logger LOG = Logger.getLogger(OsrmClient.class.getName());
    private static final String URL_BASE = "https://router.project-osrm.org/route/v1/driving/";
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    private static final Map<String, String> GIROS = Map.of(
            "left", " a la izquierda", "right", " a la derecha", "slight left", " levemente a la izquierda",
            "slight right", " levemente a la derecha", "sharp left", " cerrado a la izquierda",
            "sharp right", " cerrado a la derecha", "straight", " recto", "uturn", " en U");

    public List<AlternativaRutaDto> calcular(BigDecimal latO, BigDecimal lonO, BigDecimal latD, BigDecimal lonD) {
        String url = String.format(Locale.ROOT,
                "%s%.6f,%.6f;%.6f,%.6f?alternatives=true&steps=true&overview=simplified&geometries=geojson",
                URL_BASE, lonO, latO, lonD, latD);
        HttpRequest peticion = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(20))
                .header("User-Agent", "TicketPremium-GR03/1.0").GET().build();
        try {
            HttpResponse<String> respuesta = HTTP.send(peticion, HttpResponse.BodyHandlers.ofString());
            JsonObject json = JsonParser.parseString(respuesta.body()).getAsJsonObject();
            if (respuesta.statusCode() / 100 != 2 || !"Ok".equals(texto(json, "code"))) {
                throw new ExcepcionServicio(CodigoError.EXT_004,
                        List.of("No se encontró una ruta en auto hasta el estadio desde ese punto"));
            }
            List<AlternativaRutaDto> alternativas = new ArrayList<>();
            lista(json, "routes").forEach(ruta -> alternativas.add(alternativa(ruta.getAsJsonObject())));
            if (alternativas.isEmpty()) {
                throw new ExcepcionServicio(CodigoError.EXT_004);
            }
            return alternativas;
        } catch (ExcepcionServicio e) {
            throw e;
        } catch (IOException | RuntimeException e) {
            LOG.log(Level.WARNING, "OSRM no disponible: {0}", e.toString());
            throw new ExcepcionServicio(CodigoError.EXT_004);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ExcepcionServicio(CodigoError.EXT_004);
        }
    }

    private static AlternativaRutaDto alternativa(JsonObject ruta) {
        AlternativaRutaDto dto = new AlternativaRutaDto();
        dto.distanciaMetros = ruta.get("distance").getAsDouble();
        dto.duracionSegundos = ruta.get("duration").getAsDouble();
        dto.puntos = new ArrayList<>();
        dto.pasos = new ArrayList<>();
        if (ruta.get("geometry") instanceof JsonObject geometria) {
            for (JsonElement coordenada : lista(geometria, "coordinates")) {
                PuntoRutaDto punto = new PuntoRutaDto();
                punto.longitud = coordenada.getAsJsonArray().get(0).getAsDouble();
                punto.latitud = coordenada.getAsJsonArray().get(1).getAsDouble();
                dto.puntos.add(punto);
            }
        }
        for (JsonElement tramo : lista(ruta, "legs")) {
            for (JsonElement elemento : lista(tramo.getAsJsonObject(), "steps")) {
                JsonObject origen = elemento.getAsJsonObject();
                PasoRutaDto paso = new PasoRutaDto();
                paso.instruccion = instruccion(origen);
                paso.distanciaMetros = origen.has("distance") ? origen.get("distance").getAsDouble() : 0;
                dto.pasos.add(paso);
            }
        }
        return dto;
    }

    /** "turn" + "left" + "Av. Amazonas" -> "Gira a la izquierda en Av. Amazonas". */
    private static String instruccion(JsonObject paso) {
        JsonObject maniobra = paso.getAsJsonObject("maneuver");
        String tipo = texto(maniobra, "type");
        String giro = GIROS.getOrDefault(texto(maniobra, "modifier").toLowerCase(Locale.ROOT), "");
        String via = texto(paso, "name");
        String instruccion = switch (tipo) {
            case "depart" -> "Sal" + giro;
            case "arrive" -> "Llegaste al estadio";
            case "roundabout", "rotary" -> "En la rotonda, toma la salida"
                    + (maniobra.has("exit") ? " " + maniobra.get("exit").getAsInt() : "");
            case "merge" -> "Incorpórate" + giro;
            case "fork" -> "En la bifurcación, mantente" + giro;
            case "on ramp" -> "Toma la rampa de acceso" + giro;
            case "off ramp" -> "Toma la salida" + giro;
            case "continue", "new name" -> "Continúa" + giro;
            case "end of road" -> "Al final de la vía, gira" + giro;
            default -> "Gira" + giro;
        };
        return via.isBlank() || "arrive".equals(tipo) ? instruccion : instruccion + " en " + via;
    }

    private static String texto(JsonObject objeto, String campo) {
        JsonElement valor = objeto.get(campo);
        return valor == null || valor.isJsonNull() ? "" : valor.getAsString();
    }

    private static JsonArray lista(JsonObject objeto, String campo) {
        return objeto.get(campo) instanceof JsonArray valores ? valores : new JsonArray();
    }
}
