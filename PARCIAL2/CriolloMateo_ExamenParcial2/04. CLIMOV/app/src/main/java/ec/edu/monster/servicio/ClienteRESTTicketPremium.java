package ec.edu.monster.servicio;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import ec.edu.monster.BuildConfig;
import ec.edu.monster.modelo.Conversion;
import ec.edu.monster.modelo.Cotizacion;
import ec.edu.monster.modelo.CreditoBanco;
import ec.edu.monster.modelo.CuentaBanco;
import ec.edu.monster.modelo.ErrorServicio;
import ec.edu.monster.modelo.EvaluacionBanco;
import ec.edu.monster.modelo.Factura;
import ec.edu.monster.modelo.ItemCompra;
import ec.edu.monster.modelo.LocalidadFifa;
import ec.edu.monster.modelo.MapaEstadio;
import ec.edu.monster.modelo.PartidoDisponible;
import ec.edu.monster.modelo.Reserva;
import ec.edu.monster.modelo.Sesion;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Única capa que conoce HTTP, JSON y las rutas de la API REST de TicketPremium
 * (/api/v1); el mismo contrato que el ClienteRESTTicketPremium de consola,
 * escritorio y web, con HttpURLConnection porque Android no trae
 * java.net.http. La URL sale de gradle.properties (BuildConfig.URL_SERVIDOR).
 *
 * @author Mateo Criollo
 */
public class ClienteRESTTicketPremium {

    private static final Gson GSON = new Gson();
    private final String baseUrl = BuildConfig.URL_SERVIDOR.replaceAll("/+$", "");
    private volatile Sesion sesion;

    public Sesion getSesion() {
        return sesion;
    }

    public Sesion iniciarSesion(String usuario, String clave) {
        sesion = null;
        Map<String, String> datos = new LinkedHashMap<>();
        datos.put("usuario", usuario);
        datos.put("clave", clave);
        sesion = leer(enviar("POST", "/sesiones", datos, false), Sesion.class);
        return sesion;
    }

    public void cerrarSesion() {
        try {
            if (sesion != null) {
                enviar("DELETE", "/sesiones/actual", null, true);
            }
        } catch (ErrorServicio ex) {
            // ya vencida o servidor caído: igual se sale
        } finally {
            sesion = null;
        }
    }

    public List<PartidoDisponible> partidosDisponibles() {
        return lista("/partidos/disponibles", false, PartidoDisponible.class);
    }

    public List<LocalidadFifa> localidades(String partido) {
        return lista("/partidos/" + ruta(partido) + "/localidades", false, LocalidadFifa.class);
    }

    public MapaEstadio mapaEstadio(String partido) {
        return leer(enviar("GET", "/partidos/" + ruta(partido) + "/mapa-estadio", null, true), MapaEstadio.class);
    }

    public List<Reserva> reservas() {
        return lista("/reservas", true, Reserva.class);
    }

    public List<Reserva> reservar(List<String> asientos) {
        return leerLista(enviar("POST", "/reservas", Collections.singletonMap("asientos", asientos), true), Reserva.class);
    }

    public void liberar(String asiento) {
        enviar("DELETE", "/reservas/" + ruta(asiento), null, true);
    }

    public Cotizacion cotizar(String metodoPago, Integer plazoMeses, List<ItemCompra> items) {
        return leer(enviar("POST", "/facturas/cotizacion", solicitud(metodoPago, plazoMeses, items), true), Cotizacion.class);
    }

    public Factura facturar(String metodoPago, Integer plazoMeses, List<ItemCompra> items) {
        return leer(enviar("POST", "/facturas", solicitud(metodoPago, plazoMeses, items), true), Factura.class);
    }

    public List<Factura> facturas() {
        return lista("/facturas", true, Factura.class);
    }

    public Factura factura(String numero) {
        return leer(enviar("GET", "/facturas/" + ruta(numero), null, true), Factura.class);
    }

    public Factura pagarFacturaQr(String numero, String cuenta) {
        return leer(enviar("POST", "/facturas/" + ruta(numero) + "/pago-qr", Collections.singletonMap("cuenta", cuenta),
                true), Factura.class);
    }

    public CreditoBanco amortizacion(String numero) {
        return leer(enviar("GET", "/facturas/" + ruta(numero) + "/amortizacion", null, true), CreditoBanco.class);
    }

    public byte[] qr(String numero) {
        return enviar("GET", "/facturas/" + ruta(numero) + "/qr", null, true);
    }

    public EvaluacionBanco evaluacionCredito() {
        return leer(enviar("GET", "/banca/evaluacion-credito", null, true), EvaluacionBanco.class);
    }

    public List<CuentaBanco> cuentas() {
        return lista("/banca/cuentas", true, CuentaBanco.class);
    }

    public Conversion convertir(BigDecimal monto, String moneda) {
        return leer(enviar("GET", "/conversiones?monto=" + monto.toPlainString() + "&a=" + ruta(moneda), null, false),
                Conversion.class);
    }

    // ---------------------------------------------------------------- HTTP y JSON

    private static Map<String, Object> solicitud(String metodoPago, Integer plazoMeses, List<ItemCompra> items) {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("metodoPago", metodoPago);
        cuerpo.put("plazoMeses", plazoMeses);
        cuerpo.put("items", items);
        return cuerpo;
    }

    private byte[] enviar(String metodo, String ruta, Object cuerpo, boolean protegido) {
        HttpURLConnection con = null;
        try {
            con = (HttpURLConnection) new URL(baseUrl + ruta).openConnection();
            con.setConnectTimeout(8000);
            con.setReadTimeout(30000);
            con.setInstanceFollowRedirects(false); // no enviar el token a otro host
            con.setRequestMethod(metodo);
            con.setRequestProperty("Accept", "application/json, image/png");
            if (protegido) {
                Sesion s = sesion;
                if (s == null) {
                    throw new ErrorServicio("AUTH-003", "Debe iniciar sesión.");
                }
                con.setRequestProperty("Authorization", "Bearer " + s.token());
            }
            if (cuerpo != null) {
                con.setDoOutput(true);
                con.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                try (OutputStream out = con.getOutputStream()) {
                    out.write(GSON.toJson(cuerpo).getBytes(StandardCharsets.UTF_8));
                }
            }
            int estado = con.getResponseCode();
            if (estado >= 200 && estado < 300) {
                return bytes(con.getInputStream());
            }
            throw problema(estado, bytes(con.getErrorStream()));
        } catch (IOException ex) {
            throw new ErrorServicio("No se pudo conectar con TicketPremium (" + baseUrl + ").", ex);
        } finally {
            if (con != null) {
                con.disconnect();
            }
        }
    }

    private ErrorServicio problema(int estado, byte[] cuerpo) {
        String codigo = null;
        String detalle = "Error HTTP " + estado;
        try {
            JsonObject p = JsonParser.parseString(texto(cuerpo)).getAsJsonObject();
            codigo = p.has("codigo") ? p.get("codigo").getAsString() : null;
            detalle = p.has("detail") ? p.get("detail").getAsString() : detalle;
        } catch (RuntimeException ex) {
            // cuerpo que no es JSON
        }
        if ("AUTH-003".equals(codigo)) {
            sesion = null;
        }
        return new ErrorServicio(codigo, detalle);
    }

    private static byte[] bytes(InputStream in) throws IOException {
        if (in == null) {
            return new byte[0];
        }
        try (InputStream entrada = in) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            for (int n; (n = entrada.read(buffer)) > 0; ) {
                out.write(buffer, 0, n);
            }
            return out.toByteArray();
        }
    }

    private <T> List<T> lista(String ruta, boolean protegido, Class<T> tipo) {
        return leerLista(enviar("GET", ruta, null, protegido), tipo);
    }

    private static <T> T leer(byte[] cuerpo, Class<T> tipo) {
        return GSON.fromJson(texto(cuerpo), tipo);
    }

    private static <T> List<T> leerLista(byte[] cuerpo, Class<T> tipo) {
        Type lista = TypeToken.getParameterized(List.class, tipo).getType();
        return GSON.fromJson(texto(cuerpo), lista);
    }

    private static String texto(byte[] cuerpo) {
        return new String(cuerpo, StandardCharsets.UTF_8);
    }

    private static String ruta(String valor) {
        try {
            return URLEncoder.encode(valor == null ? "" : valor.trim(), "UTF-8").replace("+", "%20");
        } catch (java.io.UnsupportedEncodingException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
