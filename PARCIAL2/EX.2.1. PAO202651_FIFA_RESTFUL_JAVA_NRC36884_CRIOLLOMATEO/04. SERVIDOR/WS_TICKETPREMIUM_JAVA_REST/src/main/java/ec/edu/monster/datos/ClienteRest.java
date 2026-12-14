package ec.edu.monster.datos;

import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.servicios.ExcepcionServicio;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbException;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Cliente HTTP de otro sistema (Federación o Core): envía X-Api-Key y
 * traduce las respuestas.
 * <ul>
 * <li>2xx: el objeto leído con JSON-B</li>
 * <li>error de negocio del otro sistema: la misma ExcepcionServicio, con su detalle</li>
 * <li>sin respuesta, tiempo agotado, 5xx o clave rechazada: EXT-001, y la causa queda en el log</li>
 * </ul>
 *
 * @author Mateo Criollo
 */
public class ClienteRest {

    private static final Logger LOG = Logger.getLogger(ClienteRest.class.getName());
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private static final Jsonb JSONB = JsonbBuilder.create();

    /**
     * Cuerpo application/problem+json de los errores del otro sistema.
     */
    public static class Problema {

        public int status;
        public String detail;
        public String codigo;
    }

    private final String nombre;
    private final String url;
    private final String clave;

    /**
     * Lee "prefijo.url" y "prefijo.claveApi" de db.properties.
     */
    public ClienteRest(String nombre, String prefijo) {
        this.nombre = nombre;
        String base = ConexionBD.getInstancia().propiedad(prefijo + ".url");
        this.url = base.isEmpty() ? null : (base.endsWith("/") ? base : base + "/");
        String valor = ConexionBD.getInstancia().propiedad(prefijo + ".claveApi");
        this.clave = valor.isEmpty() ? null : valor;
    }

    public <T> T get(String ruta, Class<T> tipo) throws ExcepcionServicio {
        return enviar(peticion(ruta).GET(), tipo);
    }

    public <T> T post(String ruta, Object cuerpo, Class<T> tipo) throws ExcepcionServicio {
        return enviar(peticion(ruta).header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(JSONB.toJson(cuerpo), StandardCharsets.UTF_8)), tipo);
    }

    public static String codificar(String valor) {
        return URLEncoder.encode(valor == null ? "" : valor, StandardCharsets.UTF_8);
    }

    private HttpRequest.Builder peticion(String ruta) throws ExcepcionServicio {
        if (url == null || clave == null) {
            LOG.log(Level.SEVERE, "Falta la URL o la clave de API de {0} en db.properties", nombre);
            throw new ExcepcionServicio(CodigoError.EXT_001);
        }
        return HttpRequest.newBuilder(URI.create(url + ruta))
                .timeout(Duration.ofSeconds(15))
                .header("X-Api-Key", clave)
                .header("Accept", "application/json");
    }

    private <T> T enviar(HttpRequest.Builder peticion, Class<T> tipo) throws ExcepcionServicio {
        HttpRequest solicitud = peticion.build();
        HttpResponse<String> respuesta;
        try {
            respuesta = HTTP.send(solicitud, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            LOG.log(Level.WARNING, "{0} no respondió a {1}: {2}", new Object[]{nombre, solicitud.uri(), e.toString()});
            throw new ExcepcionServicio(CodigoError.EXT_001, nombre + " no está disponible");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ExcepcionServicio(CodigoError.EXT_001, e);
        }
        try {
            if (respuesta.statusCode() / 100 == 2) {
                return JSONB.fromJson(respuesta.body(), tipo);
            }
            Problema problema = JSONB.fromJson(respuesta.body(), Problema.class);
            CodigoError codigo = problema == null ? null : CodigoError.delRemoto(problema.codigo);
            if (codigo != null) {
                throw new ExcepcionServicio(codigo, problema.detail != null ? problema.detail : codigo.getMensaje());
            }
            LOG.log(Level.SEVERE, "{0} respondió {1} {2} a {3}", new Object[]{nombre, respuesta.statusCode(),
                problema == null ? "" : problema.codigo, solicitud.uri()});
            throw new ExcepcionServicio(CodigoError.EXT_001, nombre + " no pudo atender la operación");
        } catch (JsonbException e) {
            LOG.log(Level.SEVERE, "Respuesta de " + nombre + " no reconocida en " + solicitud.uri(), e);
            throw new ExcepcionServicio(CodigoError.EXT_001, e);
        }
    }
}
