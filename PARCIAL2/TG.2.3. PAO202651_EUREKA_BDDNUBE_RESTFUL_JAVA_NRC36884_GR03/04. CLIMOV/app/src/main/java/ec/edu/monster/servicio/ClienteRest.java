package ec.edu.monster.servicio;
import com.google.gson.*;
import ec.edu.monster.BuildConfig;
import ec.edu.monster.modelo.ErrorServicioModelo;
import java.io.*;
import java.math.BigDecimal;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Transporte REST HTTP/1.1; no reintenta escrituras ni sigue redirecciones. */
public class ClienteRest {
    public static final String URL_BASE_POR_DEFECTO = BuildConfig.URL_SERVIDOR;
    private static final Gson GSON = new Gson();
    private final String urlBase;
    public ClienteRest() { this(URL_BASE_POR_DEFECTO); }
    public ClienteRest(String urlBase) {
        URI uri = URI.create(urlBase);
        if (!"http".equalsIgnoreCase(uri.getScheme()) && !"https".equalsIgnoreCase(uri.getScheme()))
            throw new IllegalArgumentException("La URL debe usar HTTP o HTTPS.");
        this.urlBase = urlBase.replaceAll("/+$", "");
    }
    public JsonObject solicitar(String metodo, String ruta, String token, JsonObject datos) {
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL(urlBase + ruta).openConnection();
            c.setConnectTimeout(8000);
            c.setReadTimeout(30000);
            c.setInstanceFollowRedirects(false);
            c.setRequestMethod(metodo);
            c.setRequestProperty("Accept", "application/json");
            if (token != null) c.setRequestProperty("Authorization", "Bearer " + token);
            if (datos != null) {
                c.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                c.setDoOutput(true);
                try (OutputStream out = c.getOutputStream()) {
                    out.write(datos.toString().getBytes(StandardCharsets.UTF_8));
                }
            }
            int status = c.getResponseCode();
            InputStream entrada = status >= 400 ? c.getErrorStream() : c.getInputStream();
            if (entrada == null) throw new ErrorServicioModelo(null, "Respuesta vacía (HTTP " + status + ").");
            JsonObject d;
            try (Reader lector = new InputStreamReader(entrada, StandardCharsets.UTF_8)) {
                d = JsonParser.parseReader(lector).getAsJsonObject();
            } catch (RuntimeException ex) {
                throw new ErrorServicioModelo(null, "Respuesta no JSON del servidor (HTTP " + status + ").");
            }
            if (status < 200 || status >= 300 || !"OK".equals(texto(d, "estado")))
                throw new ErrorServicioModelo(texto(d, "codigo"), texto(d, "mensaje") == null
                        ? "Error HTTP " + status : texto(d, "mensaje"));
            return d;
        } catch (IOException ex) {
            throw new ErrorServicioModelo("No se pudo conectar con el servidor REST. Verifica la dirección y Payara.", ex);
        } finally { if (c != null) c.disconnect(); }
    }
    public static JsonObject json(Object... pares) {
        JsonObject d = new JsonObject();
        for (int i=0; i<pares.length; i+=2) d.add((String) pares[i], GSON.toJsonTree(pares[i+1]));
        return d;
    }
    public static String cod(Object valor) {
        try { return URLEncoder.encode(valor == null ? "" : valor.toString(), "UTF-8").replace("+", "%20"); }
        catch (UnsupportedEncodingException ex) { throw new IllegalStateException(ex); }
    }
    public static String texto(JsonObject d, String campo) {
        JsonElement v = d == null ? null : d.get(campo);
        return v == null || v.isJsonNull() ? null : v.getAsString();
    }
    public static JsonObject hijo(JsonObject d, String campo) {
        JsonElement v = d == null ? null : d.get(campo);
        return v == null || v.isJsonNull() ? null : v.getAsJsonObject();
    }
    public static List<JsonObject> lista(JsonObject d, String campo) {
        List<JsonObject> lista = new ArrayList<>();
        JsonElement v = d == null ? null : d.get(campo);
        if (v != null && !v.isJsonNull()) for (JsonElement item : v.getAsJsonArray()) lista.add(item.getAsJsonObject());
        return lista;
    }
    public static BigDecimal decimal(JsonObject d, String campo) {
        String v = texto(d,campo); return v == null ? null : new BigDecimal(v);
    }
    public static Integer entero(JsonObject d, String campo) {
        String v = texto(d,campo); return v == null ? null : Integer.valueOf(v);
    }
    public static long largo(JsonObject d, String campo) {
        String v = texto(d,campo); return v == null ? 0L : Long.parseLong(v);
    }
    public static double doble(JsonObject d, String campo) {
        String v = texto(d,campo); return v == null ? 0d : Double.parseDouble(v);
    }
    public static boolean booleano(JsonObject d, String campo) { return Boolean.parseBoolean(texto(d,campo)); }
}
