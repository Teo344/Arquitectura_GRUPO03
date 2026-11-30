package ec.edu.monster.integration;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ec.edu.monster.config.Configuracion;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Cliente HTTP de la API REST Frankfurter v2 (https://api.frankfurter.dev, sin clave).
 *
 * <pre>
 *   GET {base}/rate/USD/PEN  → 200 {"date":"2026-11-30","base":"USD","quote":"PEN","rate":3.4696}
 *   GET {base}/rate/USD/XYZ  → 422 {"status":422,"message":"invalid currency: XYZ"}
 * </pre>
 *
 * Se usa la v2 porque la v1 (solo BCE) no tiene PEN. La URL base se puede cambiar con
 * {@code frankfurter.url} en db.properties (o -Dfrankfurter.url=...).
 */
public class FrankfurterClient {

    public static final String URL_POR_DEFECTO = "https://api.frankfurter.dev/v2";
    private static final Duration TIEMPO_CONEXION = Duration.ofSeconds(10);
    private static final Duration TIEMPO_PETICION = Duration.ofSeconds(15);
    private static final Logger LOG = Logger.getLogger(FrankfurterClient.class.getName());
    private static final ObjectMapper JSON = new ObjectMapper()
            .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS); // tasa exacta, sin pasar por double

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(TIEMPO_CONEXION)
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private final String urlBase;

    public FrankfurterClient() {
        this(Configuracion.valor("frankfurter.url", URL_POR_DEFECTO));
    }

    /** Con otra URL base (las pruebas usan una URL inválida para simular la caída, INT03). */
    public FrankfurterClient(String urlBase) {
        this.urlBase = urlBase.endsWith("/") ? urlBase.substring(0, urlBase.length() - 1) : urlBase;
    }

    /** Respuesta de /rate leída del JSON. */
    public record Tasa(String base, String quote, BigDecimal rate, LocalDate date) {
    }

    /**
     * Consulta la tasa {@code origen → destino}.
     *
     * @throws MonedaNoAdmitidaException si la API responde 422 o 404 (moneda desconocida)
     * @throws ServicioExternoException  si no hay red, hay timeout, 5xx o JSON inválido
     */
    public Tasa consultarTasa(String origen, String destino) {
        HttpResponse<String> respuesta = get("/rate/" + origen + "/" + destino);
        int estado = respuesta.statusCode();
        if (estado == 422 || estado == 404) {
            throw new MonedaNoAdmitidaException(monedaRechazada(respuesta.body(), origen, destino));
        }
        if (estado != 200) {
            LOG.log(Level.WARNING, "Frankfurter respondió HTTP {0} para {1}/{2}", new Object[]{estado, origen, destino});
            throw new ServicioExternoException();
        }
        try {
            JsonNode json = JSON.readTree(respuesta.body());
            BigDecimal tasa = json.path("rate").decimalValue();
            String fecha = json.path("date").asText(null);
            if (!json.path("rate").isNumber() || tasa.signum() <= 0 || fecha == null) {
                throw new IOException("respuesta sin rate o date");
            }
            return new Tasa(json.path("base").asText(origen), json.path("quote").asText(destino),
                    tasa, LocalDate.parse(fecha));
        } catch (IOException | DateTimeParseException e) {
            LOG.log(Level.WARNING, "Respuesta de Frankfurter no válida: {0}", e.getMessage());
            throw new ServicioExternoException(e);
        }
    }

    private HttpResponse<String> get(String ruta) {
        HttpRequest peticion;
        try {
            peticion = HttpRequest.newBuilder(URI.create(urlBase + ruta))
                    .timeout(TIEMPO_PETICION)
                    .header("Accept", "application/json")
                    .header("User-Agent", "EurekaBankMashup/1.0 (taller academico)")
                    .GET()
                    .build();
        } catch (IllegalArgumentException e) {
            LOG.log(Level.WARNING, "URL de Frankfurter no válida: {0}", urlBase);
            throw new ServicioExternoException(e);
        }
        try {
            return HTTP.send(peticion, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            // Incluye HttpTimeoutException y HttpConnectTimeoutException
            LOG.log(Level.WARNING, "Frankfurter no respondió ({0}): {1}",
                    new Object[]{e.getClass().getSimpleName(), e.getMessage()});
            throw new ServicioExternoException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServicioExternoException(e);
        }
    }

    /** Código rechazado según el mensaje "invalid currency: XYZ" (o el par si no se puede leer). */
    private static String monedaRechazada(String cuerpo, String origen, String destino) {
        try {
            String mensaje = JSON.readTree(cuerpo).path("message").asText("");
            int i = mensaje.indexOf("currency:");
            if (i >= 0) {
                return mensaje.substring(i + "currency:".length()).trim();
            }
        } catch (IOException e) {
            // cuerpo no JSON: se informa el par completo
        }
        return origen + " o " + destino;
    }
}
