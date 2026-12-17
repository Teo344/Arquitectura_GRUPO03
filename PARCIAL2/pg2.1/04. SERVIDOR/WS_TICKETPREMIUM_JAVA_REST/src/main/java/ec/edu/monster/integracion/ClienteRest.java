package ec.edu.monster.integracion;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import ec.edu.monster.datos.ConexionBD;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.vista.ConversorJson;
import jakarta.inject.Inject;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.StreamSupport;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Cliente HTTP de los otros dos sistemas (la Federación y el Banco). Envía la clave de API en
 * X-Clave-Api y lee la respuesta {estado, codigo, mensaje, datos}. Un error de negocio del otro
 * sistema se lanza como {@link ExcepcionRemota}; si el sistema no responde, no está desplegado, no
 * acepta la clave o falla por dentro, se lanza el código "caído" (503).
 *
 * @author carlo
 */
public abstract class ClienteRest {

    private static final Logger LOG = Logger.getLogger(ClienteRest.class.getName());

    /** HTTP/1.1 explícito: la mejora a HTTP/2 de un POST retrasa su cuerpo en Payara. */
    private static final HttpClient HTTP = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(10)).build();

    private final String nombre;
    private final String propiedadClave;
    private final CodigoError caido;

    @Inject
    @ConfigProperty(name = "integracion.segundos-espera", defaultValue = "15")
    int segundosEspera;

    protected ClienteRest(String nombre, String propiedadClave, CodigoError caido) {
        this.nombre = nombre;
        this.propiedadClave = propiedadClave;
        this.caido = caido;
    }

    protected abstract String url();

    protected <T> T get(String ruta, Type tipo) {
        return enviar("GET", ruta, null, tipo);
    }

    protected <T> T post(String ruta, Object cuerpo, Type tipo) {
        return enviar("POST", ruta, cuerpo, tipo);
    }

    protected <T> T put(String ruta, Type tipo) {
        return enviar("PUT", ruta, null, tipo);
    }

    /** Petición de la que solo importa que haya terminado bien. */
    protected void ejecutar(String metodo, String ruta, Object cuerpo) {
        bytes(metodo, ruta, cuerpo);
    }

    /** Un recurso binario (la imagen PNG del QR). */
    protected byte[] bytes(String ruta) {
        return bytes("GET", ruta, null);
    }

    private <T> T enviar(String metodo, String ruta, Object cuerpo, Type tipo) {
        byte[] contenido = bytes(metodo, ruta, cuerpo);
        try {
            JsonObject raiz = objeto(contenido);
            if (raiz.has("datos")) {
                return ConversorJson.leer(raiz.get("datos"), tipo);
            }
            LOG.log(Level.SEVERE, "{0} respondió sin datos en {1}", new Object[]{nombre, ruta});
        } catch (JsonParseException e) {
            LOG.log(Level.SEVERE, "{0} respondió un cuerpo inesperado en {1}: {2}", new Object[]{nombre, ruta, e.getMessage()});
        }
        throw new ExcepcionServicio(caido);
    }

    private byte[] bytes(String metodo, String ruta, Object cuerpo) {
        String clave = ConexionBD.getInstancia().propiedad(propiedadClave);
        HttpRequest.Builder peticion = HttpRequest.newBuilder(URI.create(url() + ruta))
                .timeout(Duration.ofSeconds(segundosEspera))
                .header("Accept", "application/json")
                .header("X-Clave-Api", clave == null ? "" : clave);
        if (cuerpo == null) {
            peticion.method(metodo, HttpRequest.BodyPublishers.noBody());
        } else {
            peticion.header("Content-Type", "application/json; charset=utf-8")
                    .method(metodo, HttpRequest.BodyPublishers.ofString(ConversorJson.escribir(cuerpo)));
        }
        try {
            HttpResponse<byte[]> respuesta = HTTP.send(peticion.build(), HttpResponse.BodyHandlers.ofByteArray());
            if (respuesta.statusCode() / 100 != 2) {
                throw error(respuesta.statusCode(), respuesta.body());
            }
            return respuesta.body();
        } catch (IOException e) {
            LOG.log(Level.WARNING, "{0} no responde en {1}: {2}", new Object[]{nombre, ruta, e.toString()});
            throw new ExcepcionServicio(caido);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ExcepcionServicio(caido);
        }
    }

    /**
     * Error de negocio del otro sistema: se reenvía. Clave rechazada, falla interna o una respuesta
     * sin su JSON (la página 404 de Payara cuando la aplicación está detenida): "caído".
     */
    private ExcepcionServicio error(int estado, byte[] contenido) {
        String codigo = null;
        try {
            JsonObject raiz = objeto(contenido);
            codigo = texto(raiz, "codigo");
            if (codigo != null && estado != 401 && estado < 500 && !codigo.startsWith("HTTP-")) {
                return new ExcepcionRemota(codigo, texto(raiz, "mensaje"), estado, detalles(raiz.get("detalles")));
            }
        } catch (JsonParseException e) {
            LOG.log(Level.FINE, "Sin cuerpo JSON: {0}", e.getMessage());
        }
        LOG.log(Level.WARNING, "{0} respondió {1} {2}", new Object[]{nombre, estado, codigo});
        return new ExcepcionServicio(caido);
    }

    private static JsonObject objeto(byte[] contenido) {
        JsonElement raiz = ConversorJson.analizar(new String(contenido, StandardCharsets.UTF_8));
        if (!raiz.isJsonObject()) {
            throw new JsonParseException("No es un objeto");
        }
        return raiz.getAsJsonObject();
    }

    private static String texto(JsonObject objeto, String campo) {
        JsonElement valor = objeto.get(campo);
        return valor == null || !valor.isJsonPrimitive() ? null : valor.getAsString();
    }

    private static List<String> detalles(JsonElement lista) {
        return lista instanceof JsonArray a
                ? StreamSupport.stream(a.spliterator(), false).map(JsonElement::getAsString).toList() : null;
    }
}
