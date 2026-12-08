package ec.edu.monster.pruebas;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import ec.edu.monster.datos.ConexionBD;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.Duration;

/**
 * Utilidades de las pruebas v2 REST: envía peticiones JSON al servidor desplegado con la cabecera
 * Authorization: Bearer, lee la respuesta (código HTTP y JSON), cuenta los [OK]/[FALLA] y ejecuta
 * la consulta de cuadre (saldo = suma de movimientos, contador = último movimiento) contra la BD de
 * db.properties.
 * <p>
 * El código HTTP esperado de cada error se escribe aquí a mano (sección 4.2 del README del grupo),
 * sin reutilizar MapeadorExcepciones, para que la prueba lo compruebe de verdad.
 *
 * @author carlo
 */
public final class ClienteRestPrueba {

    public static final String URL = "http://localhost:8080/WS_EUREKA_NUBE_JAVA_REST/api/";
    public static final String CLAVE = "MONSTER9";

    /**
     * HTTP/1.1 explícito: por defecto HttpClient intenta la mejora a HTTP/2 (h2c) y, con varios POST
     * simultáneos, Payara (Grizzly) se queda esperando el cuerpo ("Blocking read timeout").
     */
    private static final HttpClient HTTP = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(8)).build();

    private int fallidas;

    /** Respuesta del servidor: código HTTP y cuerpo JSON (objeto vacío si no era JSON). */
    public record Respuesta(int http, JsonObject json) {

        /** OK-000 en una respuesta exitosa o el código de ErrorServicio. */
        public String codigo() {
            return texto("codigo");
        }

        /** Valor de un campo por ruta con puntos ("pago.referencia"), o null. */
        public String texto(String ruta) {
            JsonElement e = elemento(ruta);
            return e == null || e.isJsonNull() ? null : e.isJsonPrimitive() ? e.getAsString() : e.toString();
        }

        /** Tamaño de un arreglo ("cobros.establecimientos"); 0 si no viene. */
        public int tamano(String ruta) {
            JsonElement e = elemento(ruta);
            return e != null && e.isJsonArray() ? e.getAsJsonArray().size() : 0;
        }

        public JsonArray arreglo(String ruta) {
            JsonElement e = elemento(ruta);
            return e != null && e.isJsonArray() ? e.getAsJsonArray() : new JsonArray();
        }

        public boolean contiene(String texto) {
            return json.toString().contains(texto);
        }

        private JsonElement elemento(String ruta) {
            JsonElement actual = json;
            for (String parte : ruta.split("\\.")) {
                if (actual == null || !actual.isJsonObject()) {
                    return null;
                }
                actual = actual.getAsJsonObject().get(parte);
            }
            return actual;
        }
    }

    public static Respuesta get(String token, String ruta) throws Exception {
        return enviar("GET", token, ruta, null);
    }

    public static Respuesta post(String token, String ruta, JsonObject cuerpo) throws Exception {
        return enviar("POST", token, ruta, cuerpo == null ? "" : cuerpo.toString());
    }

    public static Respuesta put(String token, String ruta, JsonObject cuerpo) throws Exception {
        return enviar("PUT", token, ruta, cuerpo.toString());
    }

    /** cuerpo null: sin cuerpo; en otro caso, el texto que se envía como application/json. */
    public static Respuesta enviar(String metodo, String token, String ruta, String cuerpo) throws Exception {
        HttpRequest.Builder peticion = HttpRequest.newBuilder(URI.create(URL + ruta))
                .timeout(Duration.ofSeconds(60)).header("Accept", "application/json");
        if (token != null) {
            peticion.header("Authorization", "Bearer " + token);
        }
        if (cuerpo == null) {
            peticion.method(metodo, HttpRequest.BodyPublishers.noBody());
        } else {
            peticion.header("Content-Type", "application/json")
                    .method(metodo, HttpRequest.BodyPublishers.ofString(cuerpo));
        }
        HttpResponse<String> respuesta = HTTP.send(peticion.build(), HttpResponse.BodyHandlers.ofString());
        JsonObject json;
        try {
            JsonElement leido = JsonParser.parseString(respuesta.body());
            json = leido.isJsonObject() ? leido.getAsJsonObject() : new JsonObject();
        } catch (RuntimeException e) {
            json = new JsonObject();
        }
        return new Respuesta(respuesta.statusCode(), json);
    }

    /** Objeto JSON a partir de pares nombre, valor (String, Number o null, que se omite). */
    public static JsonObject json(Object... pares) {
        JsonObject o = new JsonObject();
        for (int i = 0; i < pares.length; i += 2) {
            Object valor = pares[i + 1];
            if (valor instanceof Number n) {
                o.addProperty((String) pares[i], n);
            } else if (valor != null) {
                o.addProperty((String) pares[i], valor.toString());
            }
        }
        return o;
    }

    public static Respuesta login(String tipo, String usuario, String clave) throws Exception {
        return post(null, "autenticacion/login", json("tipo", tipo, "usuario", usuario, "clave", clave,
                "equipo", "PruebaV2"));
    }

    /** Inicia sesión y devuelve el token (null si falló). */
    public static String token(String tipo, String usuario, String clave) throws Exception {
        return login(tipo, usuario, clave).texto("token");
    }

    /** Código HTTP que el contrato fija para cada código de la respuesta. */
    public static int httpEsperado(String codigo) {
        if (codigo == null) {
            return -1;
        }
        return switch (codigo) {
            case "OK-000" -> 200;
            case "AUTH-005" -> 403;
            case "CTA-001", "AGE-001", "QR-001" -> 404;
            case "EXT-001", "EXT-002" -> 503;
            case "SYS-001" -> 500;
            default -> codigo.startsWith("AUTH") ? 401 : 400;
        };
    }

    public void comprobar(String descripcion, boolean correcto) {
        synchronized (this) {
            if (!correcto) {
                fallidas++;
            }
        }
        System.out.println((correcto ? "[OK]    " : "[FALLA] ") + descripcion);
    }

    /** Comprueba el código de la respuesta y el código HTTP que le corresponde. */
    public void esperar(String descripcion, String esperado, Respuesta respuesta) {
        String obtenido = respuesta.codigo();
        comprobar(descripcion + " -> " + respuesta.http() + " " + obtenido,
                esperado.equals(obtenido) && respuesta.http() == httpEsperado(esperado));
    }

    public void terminar() {
        System.out.println(fallidas == 0 ? "PRUEBA APROBADA" : "PRUEBA REPROBADA (" + fallidas + " fallas)");
        ConexionBD.getInstancia().cerrar();
        System.exit(fallidas == 0 ? 0 : 1);
    }

    /** Número de cuentas que no cuadran (saldo o contador); 0 es lo esperado. */
    public static int cuentasDescuadradas() throws Exception {
        String sql = """
                SELECT COUNT(*) FROM (
                    SELECT c.chr_cuencodigo,
                           c.dec_cuensaldo = COALESCE(SUM(CASE t.vch_tipoaccion WHEN 'INGRESO' THEN mv.dec_moviimporte
                                                          ELSE -mv.dec_moviimporte END), 0) AS ok_saldo,
                           c.int_cuencontmov = COALESCE(MAX(mv.int_movinumero), 0) AS ok_contador
                    FROM cuenta c
                    LEFT JOIN movimiento mv ON mv.chr_cuencodigo = c.chr_cuencodigo
                    LEFT JOIN tipomovimiento t ON t.chr_tipocodigo = mv.chr_tipocodigo
                    GROUP BY c.chr_cuencodigo, c.dec_cuensaldo, c.int_cuencontmov) x
                WHERE NOT (x.ok_saldo AND x.ok_contador)""";
        return contarFilas(sql);
    }

    /** Saldo actual de una cuenta leído directamente de la BD. */
    public static BigDecimal saldo(String cuenta) throws Exception {
        try (Connection cn = ConexionBD.getInstancia().obtenerConexion();
                Statement st = cn.createStatement();
                ResultSet rs = st.executeQuery("SELECT dec_cuensaldo FROM cuenta WHERE chr_cuencodigo = '" + cuenta + "'")) {
            rs.next();
            return rs.getBigDecimal(1);
        }
    }

    public static int contarFilas(String sql) throws Exception {
        try (Connection cn = ConexionBD.getInstancia().obtenerConexion();
                Statement st = cn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
