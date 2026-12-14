package ec.edu.monster.servicios;

import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Conversion;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbException;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Mashup de conversión de monedas con la API Frankfurter v2 (sin clave), como
 * en el Taller 2.3: la tasa USD → moneda se guarda en caché
 * conversion.cacheMinutos; si la API no responde se usa la última tasa
 * conocida aunque esté vencida.
 *
 * @author Mateo Criollo
 */
@ApplicationScoped
public class ServicioConversion {

    private static final Logger LOG = Logger.getLogger(ServicioConversion.class.getName());
    private static final String ORIGEN = "USD";
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NORMAL).build();
    private static final Jsonb JSONB = JsonbBuilder.create();

    /** Respuesta de GET /rate/USD/MXN: {"date":"2026-12-14","base":"USD","quote":"MXN","rate":17.1}. */
    public static class Tasa {

        public BigDecimal rate;
        public String date;
    }

    private record EnCache(BigDecimal tasa, LocalDate fecha, Instant obtenida) {
    }

    private final Map<String, EnCache> cache = new ConcurrentHashMap<>();

    @Inject
    @ConfigProperty(name = "frankfurter.url")
    private String url;
    @Inject
    @ConfigProperty(name = "conversion.cacheMinutos")
    private long minutos;

    public Conversion convertir(BigDecimal monto, String moneda) throws ExcepcionServicio {
        BigDecimal valor = ServicioValidacion.positivo(monto, "monto");
        String destino = moneda == null ? "" : moneda.trim().toUpperCase();
        if (!destino.matches("[A-Z]{3}")) {
            throw new ExcepcionServicio(CodigoError.MON_001, "La moneda debe ser un código ISO de 3 letras (MXN, CAD, EUR)");
        }
        if (destino.equals(ORIGEN)) {
            return new Conversion(valor, ORIGEN, destino, BigDecimal.ONE, valor, LocalDate.now(), false);
        }
        EnCache guardada = cache.get(destino);
        boolean vigente = guardada != null && guardada.obtenida().plus(Duration.ofMinutes(minutos)).isAfter(Instant.now());
        EnCache tasa = guardada;
        if (!vigente) {
            try {
                tasa = consultar(destino);
                cache.put(destino, tasa);
            } catch (ExcepcionServicio e) {
                if (guardada == null || e.getCodigoError() == CodigoError.MON_001) {
                    throw e;
                }
                LOG.log(Level.WARNING, "Frankfurter no respondió: se usa la tasa en caché de {0}", destino);
            }
        }
        return new Conversion(valor, ORIGEN, destino, tasa.tasa(),
                valor.multiply(tasa.tasa()).setScale(2, RoundingMode.HALF_UP), tasa.fecha(), tasa != null && tasa == guardada);
    }

    private EnCache consultar(String destino) throws ExcepcionServicio {
        HttpRequest peticion = HttpRequest.newBuilder(URI.create(url + "/rate/" + ORIGEN + "/" + destino))
                .timeout(Duration.ofSeconds(10)).header("Accept", "application/json").GET().build();
        try {
            HttpResponse<String> respuesta = HTTP.send(peticion, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (respuesta.statusCode() == 404 || respuesta.statusCode() == 422) {
                throw new ExcepcionServicio(CodigoError.MON_001, "Moneda no admitida: " + destino);
            }
            if (respuesta.statusCode() != 200) {
                throw new IOException("HTTP " + respuesta.statusCode());
            }
            Tasa tasa = JSONB.fromJson(respuesta.body(), Tasa.class);
            if (tasa == null || tasa.rate == null || tasa.rate.signum() <= 0 || tasa.date == null) {
                throw new IOException("respuesta sin rate o date");
            }
            return new EnCache(tasa.rate, LocalDate.parse(tasa.date), Instant.now());
        } catch (IOException | JsonbException | java.time.format.DateTimeParseException e) {
            LOG.log(Level.WARNING, "Frankfurter falló para {0}: {1}", new Object[]{destino, e.toString()});
            throw new ExcepcionServicio(CodigoError.EXT_001, "El servicio de tasas de cambio no respondió");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ExcepcionServicio(CodigoError.EXT_001, e);
        }
    }
}
