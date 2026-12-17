package ec.edu.monster.pruebas;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import ec.edu.monster.datos.ConexionBD;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Utilidades de las pruebas: envía peticiones al servidor desplegado en Payara con la clave de API,
 * lee el código HTTP y el JSON, y cuenta los [OK] y [FALLA].
 *
 * @author carlo
 */
public final class ClienteRestPrueba {

    public static final String URL = System.getProperty("url", "http://localhost:8080/WS_BANCO_JAVA_REST/api/");

    /** HTTP/1.1 explícito: con la mejora a HTTP/2 y varios POST simultáneos Payara espera el cuerpo. */
    private static final HttpClient HTTP = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(8)).build();

    private int fallidas;

    public record Respuesta(int http, JsonObject json, String tipo, byte[] cuerpo) {

        public String codigo() {
            return json.has("codigo") ? json.get("codigo").getAsString() : null;
        }

        public boolean es(int estado, String codigo) {
            return http == estado && codigo.equals(codigo());
        }

        public JsonObject datos() {
            return json.getAsJsonObject("datos");
        }

        public JsonArray lista() {
            return json.getAsJsonArray("datos");
        }
    }

    public static String clave() {
        return ConexionBD.getInstancia().propiedad("api.clave");
    }

    public static Respuesta get(String ruta) {
        return enviar("GET", ruta, null, clave());
    }

    public static Respuesta post(String ruta, String cuerpo) {
        return enviar("POST", ruta, cuerpo, clave());
    }

    public static Respuesta put(String ruta) {
        return enviar("PUT", ruta, null, clave());
    }

    public static Respuesta enviar(String metodo, String ruta, String cuerpo, String clave) {
        HttpRequest.Builder peticion = HttpRequest.newBuilder(URI.create(URL + ruta)).timeout(Duration.ofSeconds(60));
        if (clave != null) {
            peticion.header("X-Clave-Api", clave);
        }
        if (cuerpo == null) {
            peticion.method(metodo, HttpRequest.BodyPublishers.noBody());
        } else {
            peticion.header("Content-Type", "application/json").method(metodo, HttpRequest.BodyPublishers.ofString(cuerpo));
        }
        try {
            HttpResponse<byte[]> respuesta = HTTP.send(peticion.build(), HttpResponse.BodyHandlers.ofByteArray());
            String tipo = respuesta.headers().firstValue("Content-Type").orElse("");
            JsonElement json = tipo.startsWith("application/json")
                    ? JsonParser.parseString(new String(respuesta.body(), java.nio.charset.StandardCharsets.UTF_8)) : new JsonObject();
            return new Respuesta(respuesta.statusCode(), json.getAsJsonObject(), tipo, respuesta.body());
        } catch (java.io.IOException e) {
            throw new IllegalStateException("El servidor no responde en " + URL + ruta, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    public synchronized void comprobar(String descripcion, boolean correcto) {
        if (!correcto) {
            fallidas++;
        }
        System.out.println((correcto ? "[OK]    " : "[FALLA] ") + descripcion);
    }

    public void terminar() {
        System.out.println(fallidas == 0 ? "PRUEBA APROBADA" : "PRUEBA REPROBADA (" + fallidas + " fallas)");
        ConexionBD.getInstancia().cerrar();
        System.exit(fallidas == 0 ? 0 : 1);
    }
}
