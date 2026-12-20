package ec.edu.monster.pruebas;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import ec.edu.monster.datos.ConexionBD;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Utilidades de las pruebas: envía peticiones a TicketPremium (y al Banco) desplegados en Payara, lee
 * el código HTTP y el JSON, y cuenta los [OK] y [FALLA].
 *
 * @author carlo
 */
public final class ClienteRestPrueba {

    private static final String SERVIDOR = System.getProperty("servidor", "http://localhost:8080/");
    public static final String URL = SERVIDOR + "WS_TICKETPREMIUM_JAVA_REST/api/";
    public static final String URL_BANCO = SERVIDOR + "WS_BANCO_JAVA_REST/";

    /** HTTP/1.1 explícito: con la mejora a HTTP/2 y varios POST simultáneos Payara espera el cuerpo. */
    private static final HttpClient HTTP = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(8)).build();

    private int fallidas;

    public record Respuesta(int http, JsonObject json, String tipo) {

        public String codigo() {
            return json.has("codigo") ? json.get("codigo").getAsString() : null;
        }

        public boolean ok() {
            return http == 200;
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

    public static String login(String usuario, String clave) {
        Respuesta r = post("autenticacion/login", null, "{\"usuario\":\"" + usuario + "\",\"clave\":\"" + clave + "\"}");
        if (!r.ok()) {
            throw new IllegalStateException("No se pudo iniciar sesión con " + usuario + ": HTTP " + r.http() + " " + r.codigo()
                    + " (revise los servidores, la base de datos y que los datos de ejemplo estén cargados)");
        }
        return texto(r.datos(), "token");
    }

    public static Respuesta get(String ruta, String token) {
        return enviar("GET", ruta, token, null);
    }

    public static Respuesta post(String ruta, String token, String cuerpo) {
        return enviar("POST", ruta, token, cuerpo);
    }

    public static Respuesta delete(String ruta, String token) {
        return enviar("DELETE", ruta, token, null);
    }

    public static Respuesta enviar(String metodo, String ruta, String token, String cuerpo) {
        return enviar(metodo, URL + ruta, "Authorization", token == null ? null : "Bearer " + token, cuerpo);
    }

    /** Petición directa al Banco, con su clave de API. */
    public static Respuesta banco(String metodo, String ruta) {
        return enviar(metodo, URL_BANCO + ruta, "X-Clave-Api", ConexionBD.getInstancia().propiedad("banco.clave-api"), null);
    }

    private static Respuesta enviar(String metodo, String url, String cabecera, String valor, String cuerpo) {
        HttpRequest.Builder peticion = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(60));
        if (valor != null) {
            peticion.header(cabecera, valor);
        }
        if (cuerpo == null) {
            peticion.method(metodo, HttpRequest.BodyPublishers.noBody());
        } else {
            peticion.header("Content-Type", "application/json").method(metodo, HttpRequest.BodyPublishers.ofString(cuerpo));
        }
        try {
            HttpResponse<String> respuesta = HTTP.send(peticion.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            String tipo = respuesta.headers().firstValue("Content-Type").orElse("");
            JsonObject json = tipo.startsWith("application/json") ? JsonParser.parseString(respuesta.body()).getAsJsonObject() : new JsonObject();
            return new Respuesta(respuesta.statusCode(), json, tipo);
        } catch (IOException e) {
            throw new IllegalStateException("El servidor no responde en " + url, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    // ---------------- Mapa de asientos ----------------

    /** Localidad 1 a 5 del partido (el último número de su código en la Federación). */
    public static JsonObject localidad(String token, String partido, int localidad) {
        return objetos(get("catalogo/partidos/" + partido + "/asientos", token).datos().get("localidades"))
                .filter(l -> texto(l, "codigoFifa").endsWith("-" + localidad)).findFirst().orElseThrow();
    }

    public static List<String> libres(String token, String partido, int localidad, int cantidad) {
        List<String> libres = objetos(localidad(token, partido, localidad).get("mapa"))
                .filter(a -> "LIBRE".equals(texto(a, "estado"))).map(a -> texto(a, "codigo")).limit(cantidad).toList();
        if (libres.size() < cantidad) {
            throw new IllegalStateException("No quedan " + cantidad + " asientos libres en " + partido + " localidad " + localidad);
        }
        return libres;
    }

    public static int disponibilidad(String token, String partido, int localidad) {
        return localidad(token, partido, localidad).get("disponibilidad").getAsInt();
    }

    public static BigDecimal precio(String token, String partido, int localidad) {
        return numero(localidad(token, partido, localidad), "precio");
    }

    public static JsonObject asiento(String token, String partido, String asiento) {
        String[] partes = asiento.split("-");
        return objetos(localidad(token, partido, Integer.parseInt(partes[partes.length - 2])).get("mapa"))
                .filter(a -> texto(a, "codigo").equals(asiento)).findFirst().orElseThrow();
    }

    /** El asiento está reservado en el carrito de esa sesión. */
    public static boolean esMio(String token, String partido, String asiento) {
        return asiento(token, partido, asiento).has("mio");
    }

    public static Respuesta reservar(String token, String asiento) {
        return post("carrito/asientos/" + asiento, token, null);
    }

    // ---------------- Ocupantes ----------------

    /** Cédula de una persona que todavía no ocupa ningún asiento, para poder repetir las pruebas. */
    public static String cedulaNueva() {
        return String.format("99%08d", ThreadLocalRandom.current().nextInt(100_000_000));
    }

    public static String ocupante(String asiento, String cedula) {
        return "{\"asiento\":\"" + asiento + "\",\"nombre\":\"Ocupante de Prueba\",\"cedula\":\"" + cedula + "\"}";
    }

    /** El campo "ocupantes" de una compra, con una persona distinta en cada asiento. */
    public static String ocupantes(List<String> asientos) {
        return "\"ocupantes\":[" + asientos.stream().map(a -> ocupante(a, cedulaNueva())).collect(Collectors.joining(",")) + "]";
    }

    /** Ejecuta los pedidos a la vez, cada uno en su hilo. */
    public static <T> List<T> simultaneas(List<Supplier<T>> pedidos) {
        return pedidos.stream().map(p -> CompletableFuture.supplyAsync(p, tarea -> new Thread(tarea).start()))
                .toList().stream().map(CompletableFuture::join).toList();
    }

    // ---------------- JSON ----------------

    public static Stream<JsonObject> objetos(JsonElement lista) {
        return StreamSupport.stream(lista.getAsJsonArray().spliterator(), false).map(JsonElement::getAsJsonObject);
    }

    public static String texto(JsonObject objeto, String campo) {
        return objeto.has(campo) ? objeto.get(campo).getAsString() : null;
    }

    public static BigDecimal numero(JsonObject objeto, String campo) {
        return objeto.get(campo).getAsBigDecimal();
    }

    public static boolean vale(JsonObject objeto, String campo, BigDecimal esperado) {
        return numero(objeto, campo).compareTo(esperado) == 0;
    }

    public static BigDecimal redondear(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }

    // ---------------- Resultado ----------------

    public void comprobar(String descripcion, boolean correcto) {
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
