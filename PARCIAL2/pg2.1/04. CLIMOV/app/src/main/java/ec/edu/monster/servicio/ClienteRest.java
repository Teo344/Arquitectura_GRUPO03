package ec.edu.monster.servicio;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import ec.edu.monster.BuildConfig;
import ec.edu.monster.modelo.ErrorServicioModelo;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * Llama a los recursos RESTful de WS_TICKETPREMIUM_JAVA_REST (/api) y lee el sobre JSON de sus respuestas. Es la
 * única clase que conoce HTTP; los servicios solo indican la ruta y los datos, y el token viaja como
 * Authorization: Bearer.
 *
 * @author Antonio Revilla
 */
public class ClienteRest {

    // URL del servidor desplegado en Payara; se configura en gradle.properties (servidor.url)
    public static final String URL_BASE_POR_DEFECTO = BuildConfig.URL_SERVIDOR;
    private static final int TIEMPO_CONEXION_MS = 8000;
    // La compra consulta a la FIFA y al banco desde el servidor: se da más margen
    private static final int TIEMPO_RESPUESTA_MS = 60000;
    private static final String ESTADO_OK = "OK";
    private static final String MONEDA_BASE = "USD";
    private static final String UTF_8 = "UTF-8";
    private static final Gson GSON = new Gson();

    private final String urlBase;

    public ClienteRest() {
        this(URL_BASE_POR_DEFECTO);
    }

    public ClienteRest(String urlBase) {
        this.urlBase = urlBase.replaceAll("/+$", "");
    }

    ContratoRest.Respuesta consultar(String token, String ruta) {
        return solicitar("GET", ruta, token, null);
    }

    /** POST crea y PUT /{codigo} actualiza. */
    void guardar(String token, String recurso, boolean nuevo, String codigo, JsonObject datos) {
        if (nuevo) {
            solicitar("POST", recurso, token, datos);
        } else {
            solicitar("PUT", recurso + "/" + cod(codigo), token, datos);
        }
    }

    /** Envía la petición y lee el sobre JSON; un error del servidor llega como ErrorServicioModelo. */
    ContratoRest.Respuesta solicitar(String metodo, String ruta, String token, JsonObject datos) {
        ContratoRest.Respuesta respuesta = leerSobre(enviar(metodo, ruta, token, datos));
        if (respuesta == null || !ESTADO_OK.equals(respuesta.estado)) {
            throw new ErrorServicioModelo(null, "El servidor devolvió una respuesta inesperada.");
        }
        return respuesta;
    }

    /** Cuerpo de la respuesta tal como llega (el JSON o la imagen de un código QR). */
    byte[] enviar(String metodo, String ruta, String token, JsonObject datos) {
        HttpURLConnection conexion = null;
        try {
            conexion = (HttpURLConnection) URI.create(urlBase + ruta).toURL().openConnection();
            conexion.setConnectTimeout(TIEMPO_CONEXION_MS);
            conexion.setReadTimeout(TIEMPO_RESPUESTA_MS);
            conexion.setInstanceFollowRedirects(false);
            conexion.setRequestMethod(metodo);
            if (token != null) {
                conexion.setRequestProperty("Authorization", "Bearer " + token);
            }
            if (datos != null) {
                conexion.setDoOutput(true);
                conexion.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                try (OutputStream salida = conexion.getOutputStream()) {
                    salida.write(datos.toString().getBytes(StandardCharsets.UTF_8));
                }
            }
            int codigoHttp = conexion.getResponseCode();
            boolean correcto = codigoHttp >= 200 && codigoHttp < 300;
            byte[] cuerpo;
            try (InputStream entrada = correcto ? conexion.getInputStream() : conexion.getErrorStream()) {
                cuerpo = leerTodo(entrada);
            }
            if (!correcto) {
                throw error(codigoHttp, leerSobre(cuerpo));
            }
            return cuerpo;
        } catch (IOException ex) {
            throw new ErrorServicioModelo("No se pudo conectar con el servidor. Verifica que Payara esté iniciado.", ex);
        } finally {
            if (conexion != null) {
                conexion.disconnect();
            }
        }
    }

    private static byte[] leerTodo(InputStream entrada) throws IOException {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        if (entrada != null) {
            byte[] bloque = new byte[8192];
            int leidos;
            while ((leidos = entrada.read(bloque)) != -1) {
                salida.write(bloque, 0, leidos);
            }
        }
        return salida.toByteArray();
    }

    /** El código, el mensaje y los detalles del error; sin el sobre JSON, el servidor no está desplegado. */
    private static ErrorServicioModelo error(int codigoHttp, ContratoRest.Respuesta respuesta) {
        if (respuesta == null || respuesta.codigo == null) {
            return new ErrorServicioModelo(null, "El servidor respondió HTTP " + codigoHttp
                    + ". Verifica que WS_TICKETPREMIUM_JAVA_REST esté desplegado.");
        }
        String mensaje = respuesta.mensaje;
        if (respuesta.detalles != null && !respuesta.detalles.isEmpty()) {
            mensaje += ": " + String.join("; ", respuesta.detalles);
        }
        return new ErrorServicioModelo(respuesta.codigo, mensaje);
    }

    /** null si el cuerpo no es el sobre JSON del servidor. */
    private static ContratoRest.Respuesta leerSobre(byte[] cuerpo) {
        try {
            return GSON.fromJson(new String(cuerpo, StandardCharsets.UTF_8), ContratoRest.Respuesta.class);
        } catch (JsonParseException ex) {
            return null;
        }
    }

    // ---------------------------------------------------------------- Lectura de "datos" y armado de peticiones

    static <T> T leer(ContratoRest.Respuesta respuesta, Class<T> tipo) {
        JsonElement datos = respuesta.datos;
        if (datos == null || datos.isJsonNull()) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió los datos solicitados.");
        }
        try {
            return GSON.fromJson(datos, tipo);
        } catch (JsonParseException ex) {
            throw new ErrorServicioModelo("El servidor devolvió datos que la app no reconoce.", ex);
        }
    }

    static <T> List<T> lista(ContratoRest.Respuesta respuesta, Class<T[]> tipo) {
        return Arrays.asList(leer(respuesta, tipo));
    }

    /** Objeto JSON con los pares nombre, valor. */
    static JsonObject json(Object... pares) {
        JsonObject datos = new JsonObject();
        for (int i = 0; i < pares.length; i += 2) {
            datos.add((String) pares[i], GSON.toJsonTree(pares[i + 1]));
        }
        return datos;
    }

    static String cod(String valor) {
        try {
            return URLEncoder.encode(valor == null ? "" : valor, UTF_8).replace("+", "%20");
        } catch (UnsupportedEncodingException ex) {
            throw new IllegalStateException(ex);
        }
    }

    static String vacioANulo(String valor) {
        return valor == null || valor.trim().isEmpty() ? null : valor;
    }

    static String monedaONulo(String moneda) {
        return MONEDA_BASE.equals(moneda) ? null : vacioANulo(moneda);
    }
}
