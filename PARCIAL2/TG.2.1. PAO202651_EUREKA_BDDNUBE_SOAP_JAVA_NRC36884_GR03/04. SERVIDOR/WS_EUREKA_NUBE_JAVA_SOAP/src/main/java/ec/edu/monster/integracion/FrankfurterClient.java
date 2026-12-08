package ec.edu.monster.integracion;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.TasaCambio;
import ec.edu.monster.servicios.ExcepcionServicio;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Cliente de la API REST Frankfurter v2 (la v1 del BCE no publica soles):
 * <pre>
 *   GET https://api.frankfurter.dev/v2/rate/USD/PEN
 *   200 {"date":"2026-11-30","base":"USD","quote":"PEN","rate":3.4696}
 *   422 {"status":422,"message":"invalid currency: XYZ"}   -> CNV-001
 * </pre>
 * Timeouts: 10 s para conectar y 15 s por petición. Cualquier otro fallo (sin red, 5xx, JSON
 * inesperado) es EXT-001: el servicio de conversión decide si usa una tasa anterior.
 *
 * @author carlo
 */
public class FrankfurterClient implements ExchangeRateProvider {

    public static final String PROVEEDOR = "Frankfurter (api.frankfurter.dev)";
    private static final Logger LOG = Logger.getLogger(FrankfurterClient.class.getName());
    private static final String URL_BASE = "https://api.frankfurter.dev/v2/rate/";

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
    private final String urlBase;

    public FrankfurterClient() {
        this(URL_BASE);
    }

    /** Para pruebas: otra URL base (por ejemplo una que no responde, para simular la caída). */
    public FrankfurterClient(String urlBase) {
        this.urlBase = urlBase.endsWith("/") ? urlBase : urlBase + "/";
    }

    @Override
    public TasaCambio obtenerTasa(String origen, String destino) throws ExcepcionServicio {
        HttpRequest peticion = HttpRequest.newBuilder(URI.create(urlBase + origen + "/" + destino))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .GET().build();
        try {
            HttpResponse<String> respuesta = http.send(peticion, HttpResponse.BodyHandlers.ofString());
            if (respuesta.statusCode() == 422 || respuesta.statusCode() == 404) {
                throw new ExcepcionServicio(CodigoError.CNV_001);
            }
            if (respuesta.statusCode() != 200) {
                LOG.log(Level.WARNING, "Frankfurter respondió {0}", respuesta.statusCode());
                throw new ExcepcionServicio(CodigoError.EXT_001);
            }
            JsonObject json = JsonParser.parseString(respuesta.body()).getAsJsonObject();
            return new TasaCambio(origen, destino, json.get("rate").getAsBigDecimal(),
                    LocalDate.parse(json.get("date").getAsString()), PROVEEDOR);
        } catch (IOException | RuntimeException e) {
            LOG.log(Level.WARNING, "Frankfurter no disponible: {0}", e.toString());
            throw new ExcepcionServicio(CodigoError.EXT_001, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ExcepcionServicio(CodigoError.EXT_001, e);
        }
    }
}
