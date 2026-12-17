package ec.edu.monster.integracion;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.servicios.ExcepcionServicio;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Cliente de la API REST Frankfurter v2:
 * <pre>
 *   GET https://api.frankfurter.dev/v2/rate/USD/MXN
 *   200 {"date":"2026-12-11","base":"USD","quote":"MXN","rate":17.5}
 * </pre>
 * Un 404 o 422 es CNV-001; cualquier otra falla (sin red, 5xx, JSON inesperado) es EXT-001.
 *
 * @author carlo
 */
public class FrankfurterClient implements ProveedorTasas {

    public static final String PROVEEDOR = "Frankfurter (api.frankfurter.dev)";
    private static final Logger LOG = Logger.getLogger(FrankfurterClient.class.getName());
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL).build();

    private final String urlBase;

    public FrankfurterClient(String urlBase) {
        this.urlBase = urlBase.endsWith("/") ? urlBase : urlBase + "/";
    }

    @Override
    public Tasa obtener(String origen, String destino) {
        HttpRequest peticion = HttpRequest.newBuilder(URI.create(urlBase + origen + "/" + destino))
                .timeout(Duration.ofSeconds(15)).header("Accept", "application/json").GET().build();
        try {
            HttpResponse<String> respuesta = HTTP.send(peticion, HttpResponse.BodyHandlers.ofString());
            if (respuesta.statusCode() == 404 || respuesta.statusCode() == 422) {
                throw new ExcepcionServicio(CodigoError.CNV_001);
            }
            if (respuesta.statusCode() != 200) {
                LOG.log(Level.WARNING, "Frankfurter respondió {0}", respuesta.statusCode());
                throw new ExcepcionServicio(CodigoError.EXT_001);
            }
            JsonObject json = JsonParser.parseString(respuesta.body()).getAsJsonObject();
            return new Tasa(json.get("rate").getAsBigDecimal(), json.get("date").getAsString());
        } catch (ExcepcionServicio e) {
            throw e;
        } catch (IOException | RuntimeException e) {
            LOG.log(Level.WARNING, "Frankfurter no disponible: {0}", e.toString());
            throw new ExcepcionServicio(CodigoError.EXT_001);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ExcepcionServicio(CodigoError.EXT_001);
        }
    }
}
