package ec.edu.monster.servicio;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import ec.edu.monster.modelo.Conversion;
import ec.edu.monster.modelo.Cotizacion;
import ec.edu.monster.modelo.CreditoBanco;
import ec.edu.monster.modelo.CuentaBanco;
import ec.edu.monster.modelo.ErrorServicio;
import ec.edu.monster.modelo.Estadio;
import ec.edu.monster.modelo.EvaluacionBanco;
import ec.edu.monster.modelo.Factura;
import ec.edu.monster.modelo.ItemCompra;
import ec.edu.monster.modelo.LocalidadFifa;
import ec.edu.monster.modelo.MapaEstadio;
import ec.edu.monster.modelo.PartidoDisponible;
import ec.edu.monster.modelo.ReporteVentas;
import ec.edu.monster.modelo.Reserva;
import ec.edu.monster.modelo.Sesion;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * Única capa que conoce HTTP, JSON y las rutas de la API REST de TicketPremium
 * (/api/v1). Guarda la sesión, envía el token como "Authorization: Bearer" y
 * convierte el JSON en los records del modelo (Gson). Los errores llegan como
 * application/problem+json y se lanzan como ErrorServicio. Los clientes nunca
 * hablan con la Federación ni con el banco: todo pasa por TicketPremium.
 *
 * @author Mateo Criollo
 */
public class ClienteRESTTicketPremium {

    private static final String PROPIEDAD_URL = "servidor.url";
    private static final Gson GSON = new Gson();

    private final String baseUrl;
    // No sigue redirecciones para no enviar el token a otro host
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8))
            .followRedirects(HttpClient.Redirect.NEVER).build();
    private Sesion sesion;

    public ClienteRESTTicketPremium() {
        this(urlConfigurada());
    }

    public ClienteRESTTicketPremium(String baseUrl) {
        this.baseUrl = baseUrl.trim().replaceAll("/+$", "");
    }

    /** -Dservidor.url tiene prioridad sobre servidor.properties. */
    private static String urlConfigurada() {
        String url = System.getProperty(PROPIEDAD_URL);
        if (url == null || url.isBlank()) {
            Properties p = new Properties();
            try (InputStream in = ClienteRESTTicketPremium.class.getResourceAsStream("/servidor.properties")) {
                if (in != null) {
                    p.load(in);
                }
            } catch (IOException ex) {
                throw new IllegalStateException("No se pudo leer servidor.properties", ex);
            }
            url = p.getProperty(PROPIEDAD_URL, "http://localhost:8080/WS_TICKETPREMIUM_JAVA_REST/api/v1");
        }
        return url;
    }

    public Sesion getSesion() {
        return sesion;
    }

    // ---------------------------------------------------------------- Sesión

    public Sesion iniciarSesion(String usuario, String clave) {
        sesion = null;
        sesion = leer(enviar("POST", "/sesiones", Map.of("usuario", usuario, "clave", clave), false), Sesion.class);
        return sesion;
    }

    /** Cierra el token en el servidor; la sesión local se borra aunque ya hubiera vencido. */
    public void cerrarSesion() {
        if (sesion == null) {
            return;
        }
        try {
            enviar("DELETE", "/sesiones/actual", null, true);
        } catch (ErrorServicio ex) {
            // ya vencida o servidor caído: igual se sale
        } finally {
            sesion = null;
        }
    }

    // ---------------------------------------------------------------- Catálogo y Federación

    public List<PartidoDisponible> partidosDisponibles() {
        return lista("/partidos/disponibles", false, PartidoDisponible.class);
    }

    public List<LocalidadFifa> localidades(String partido) {
        return lista("/partidos/" + ruta(partido) + "/localidades", false, LocalidadFifa.class);
    }

    public MapaEstadio mapaEstadio(String partido) {
        return leer(enviar("GET", "/partidos/" + ruta(partido) + "/mapa-estadio", null, true), MapaEstadio.class);
    }

    public List<Estadio> estadios() {
        return lista("/estadios", false, Estadio.class);
    }

    // ---------------------------------------------------------------- Carrito

    public List<Reserva> reservas() {
        return lista("/reservas", true, Reserva.class);
    }

    /** Reserva los asientos por 10 minutos; devuelve todo el carrito. */
    public List<Reserva> reservar(List<String> asientos) {
        return leerLista(enviar("POST", "/reservas", Map.of("asientos", asientos), true), Reserva.class);
    }

    public void liberar(String asiento) {
        enviar("DELETE", "/reservas/" + ruta(asiento), null, true);
    }

    // ---------------------------------------------------------------- Facturas

    public Cotizacion cotizar(String metodoPago, Integer plazoMeses, List<ItemCompra> items) {
        return leer(enviar("POST", "/facturas/cotizacion", solicitudFactura(metodoPago, plazoMeses, items), true),
                Cotizacion.class);
    }

    /** EFECTIVO y CREDITO quedan EMITIDA; QR queda PENDIENTE hasta pagarFacturaQr. */
    public Factura facturar(String metodoPago, Integer plazoMeses, List<ItemCompra> items) {
        return leer(enviar("POST", "/facturas", solicitudFactura(metodoPago, plazoMeses, items), true), Factura.class);
    }

    /** Mis compras (CLIENTE) o todas (ADMIN), sin detalles. */
    public List<Factura> facturas() {
        return lista("/facturas", true, Factura.class);
    }

    public Factura factura(String numero) {
        return leer(enviar("GET", "/facturas/" + ruta(numero), null, true), Factura.class);
    }

    public Factura pagarFacturaQr(String numero, String cuenta) {
        return leer(enviar("POST", "/facturas/" + ruta(numero) + "/pago-qr", Map.of("cuenta", cuenta), true),
                Factura.class);
    }

    public CreditoBanco amortizacion(String numero) {
        return leer(enviar("GET", "/facturas/" + ruta(numero) + "/amortizacion", null, true), CreditoBanco.class);
    }

    /** PNG del QR: de pago si está PENDIENTE, del boleto si ya se emitió. */
    public byte[] qr(String numero) {
        return enviar("GET", "/facturas/" + ruta(numero) + "/qr", null, true);
    }

    // ---------------------------------------------------------------- Banco (a través de TicketPremium)

    public EvaluacionBanco evaluacionCredito() {
        return leer(enviar("GET", "/banca/evaluacion-credito", null, true), EvaluacionBanco.class);
    }

    public List<CuentaBanco> cuentas() {
        return lista("/banca/cuentas", true, CuentaBanco.class);
    }

    // ---------------------------------------------------------------- Reporte y conversión

    public ReporteVentas reporteVentas(String partido) {
        return leer(enviar("GET", "/reportes/ventas-partido/" + ruta(partido), null, true), ReporteVentas.class);
    }

    public Conversion convertir(BigDecimal monto, String moneda) {
        return leer(enviar("GET", "/conversiones?monto=" + monto.toPlainString() + "&a=" + ruta(moneda), null, false),
                Conversion.class);
    }

    // ---------------------------------------------------------------- CRUD genérico (ADMIN)

    /**
     * Filas de un catálogo (paises, estadios, localidades, partidos, clientes)
     * como texto, en el orden de los campos del JSON.
     */
    public List<Map<String, String>> catalogo(String recurso) {
        JsonElement json = JsonParser.parseString(texto(enviar("GET", "/" + ruta(recurso), null, true)));
        return json.getAsJsonArray().asList().stream().map(e -> {
            Map<String, String> fila = new LinkedHashMap<>();
            e.getAsJsonObject().entrySet().forEach(c -> fila.put(c.getKey(),
                    c.getValue().isJsonNull() ? "" : c.getValue().getAsString()));
            return fila;
        }).toList();
    }

    public void crear(String recurso, JsonObject datos) {
        enviar("POST", "/" + ruta(recurso), datos, true);
    }

    public void actualizar(String recurso, String codigo, JsonObject datos) {
        enviar("PUT", "/" + ruta(recurso) + "/" + ruta(codigo), datos, true);
    }

    public void eliminar(String recurso, String codigo) {
        enviar("DELETE", "/" + ruta(recurso) + "/" + ruta(codigo), null, true);
    }

    // ---------------------------------------------------------------- HTTP y JSON

    private static Map<String, Object> solicitudFactura(String metodoPago, Integer plazoMeses, List<ItemCompra> items) {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("metodoPago", metodoPago);
        cuerpo.put("plazoMeses", plazoMeses);
        cuerpo.put("items", items);
        return cuerpo;
    }

    /** Devuelve el cuerpo de una respuesta 2xx; si no, lanza el problema que envió el servidor. */
    private byte[] enviar(String metodo, String ruta, Object cuerpo, boolean protegido) {
        HttpRequest.Builder peticion = HttpRequest.newBuilder(URI.create(baseUrl + ruta))
                .timeout(Duration.ofSeconds(30)).header("Accept", "application/json, image/png");
        if (protegido) {
            if (sesion == null) {
                throw new ErrorServicio("AUTH-003", "Debe iniciar sesión.");
            }
            peticion.header("Authorization", "Bearer " + sesion.token());
        }
        peticion.method(metodo, cuerpo == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(GSON.toJson(cuerpo), StandardCharsets.UTF_8));
        if (cuerpo != null) {
            peticion.header("Content-Type", "application/json; charset=UTF-8");
        }
        HttpResponse<byte[]> respuesta;
        try {
            respuesta = http.send(peticion.build(), HttpResponse.BodyHandlers.ofByteArray());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ErrorServicio("La petición fue interrumpida.", ex);
        } catch (IOException ex) {
            throw new ErrorServicio("No se pudo conectar con TicketPremium (" + baseUrl + ").", ex);
        }
        int estado = respuesta.statusCode();
        if (estado >= 200 && estado < 300) {
            return respuesta.body();
        }
        String codigo = null;
        String detalle = "Error HTTP " + estado;
        try {
            JsonObject problema = JsonParser.parseString(texto(respuesta.body())).getAsJsonObject();
            codigo = problema.has("codigo") ? problema.get("codigo").getAsString() : null;
            detalle = problema.has("detail") ? problema.get("detail").getAsString() : detalle;
        } catch (RuntimeException ex) {
            // cuerpo que no es JSON (p. ej. página de error de Payara)
        }
        if ("AUTH-003".equals(codigo)) {
            sesion = null;
        }
        throw new ErrorServicio(codigo, detalle);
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
        return URLEncoder.encode(valor == null ? "" : valor.trim(), StandardCharsets.UTF_8).replace("+", "%20");
    }
}
