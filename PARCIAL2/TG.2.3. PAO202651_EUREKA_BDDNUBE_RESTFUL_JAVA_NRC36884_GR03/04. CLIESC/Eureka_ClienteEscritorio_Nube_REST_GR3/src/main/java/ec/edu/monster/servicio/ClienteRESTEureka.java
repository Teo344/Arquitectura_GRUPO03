package ec.edu.monster.servicio;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import ec.edu.monster.modelo.AgenciaModelo;
import ec.edu.monster.modelo.CobrosModelo;
import ec.edu.monster.modelo.CodigoQRModelo;
import ec.edu.monster.modelo.ConversionModelo;
import ec.edu.monster.modelo.CuentaModelo;
import ec.edu.monster.modelo.ErrorServicioModelo;
import ec.edu.monster.modelo.EstablecimientoModelo;
import ec.edu.monster.modelo.MisCuentasModelo;
import ec.edu.monster.modelo.MovimientoModelo;
import ec.edu.monster.modelo.PagoModelo;
import ec.edu.monster.modelo.QRValidadoModelo;
import ec.edu.monster.modelo.ResultadoTransaccionModelo;
import ec.edu.monster.modelo.RutaModelo;
import ec.edu.monster.modelo.SaldosConvertidosModelo;
import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.ContratoRESTEureka.Respuesta;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.InetAddress;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * Única capa que conoce HTTP, JSON y las rutas de la API REST de EurekaBank v2 (/api). Guarda la
 * sesión activa, envía el token en la cabecera Authorization: Bearer y convierte las respuestas en
 * objetos del modelo y los errores JSON {estado, codigo, mensaje} en ErrorServicioModelo. Tiene
 * los mismos métodos que ClienteWSEureka del escritorio SOAP (TG.2.1): el modelo, los
 * controladores y las vistas son los mismos en los dos escritorios. Nunca se conecta a la base
 * de datos.
 */
public class ClienteRESTEureka {

    private static final String ARCHIVO_CONFIGURACION = "/servidor.properties";
    private static final String PROPIEDAD_URL = "servidor.url";
    private static final String ESTADO_OK = "OK";
    private static final String SESION_INVALIDA = "AUTH-003";
    private static final String TIPO_JSON = "application/json";

    private static final Duration TIEMPO_CONEXION = Duration.ofSeconds(8);
    // OSRM y Frankfurter se consultan en el servidor: una ruta puede tardar varios segundos
    private static final Duration TIEMPO_RESPUESTA = Duration.ofSeconds(30);

    private static final Gson GSON = new Gson();

    private final String baseUrl;
    /*
     * Un solo cliente HTTP reutiliza las conexiones. No sigue redirecciones (para no enviar el token
     * a otro host) y usa HTTP/1.1: la mejora a HTTP/2 (h2c) hace que Payara pierda el cuerpo de
     * algunos POST.
     */
    private final HttpClient http;
    private SesionModelo sesion;

    public ClienteRESTEureka() {
        this.baseUrl = obtenerBaseConfigurada();
        this.http = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(TIEMPO_CONEXION)
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    // -Dservidor.url tiene prioridad sobre servidor.properties (RNF-010)
    private static String obtenerBaseConfigurada() {
        String base = System.getProperty(PROPIEDAD_URL);
        if (base == null || base.isBlank()) {
            Properties propiedades = new Properties();
            try (InputStream entrada = ClienteRESTEureka.class.getResourceAsStream(ARCHIVO_CONFIGURACION)) {
                if (entrada == null) {
                    throw new IllegalStateException("No se encontro el archivo " + ARCHIVO_CONFIGURACION + ".");
                }
                propiedades.load(entrada);
            } catch (IOException ex) {
                throw new IllegalStateException("No se pudo leer " + ARCHIVO_CONFIGURACION + ".", ex);
            }
            base = propiedades.getProperty(PROPIEDAD_URL);
        }
        if (base == null || base.isBlank()) {
            throw new IllegalStateException("La URL del servidor (" + PROPIEDAD_URL + ") es obligatoria.");
        }
        String normalizada = base.trim().replaceAll("/+$", "");
        String esquema = URI.create(normalizada).getScheme();
        if (!"http".equalsIgnoreCase(esquema) && !"https".equalsIgnoreCase(esquema)) {
            throw new IllegalStateException("La URL del servidor debe usar HTTP o HTTPS.");
        }
        return normalizada;
    }

    public String getEndpointActivo() {
        return baseUrl;
    }

    public SesionModelo getSesion() {
        return sesion;
    }

    // ---------------------------------------------------------------- Autenticación

    /** tipo: CAJERO o CLIENTE. */
    public SesionModelo iniciarSesion(String tipo, String usuario, String clave) {
        sesion = null;
        JsonObject datos = new JsonObject();
        datos.addProperty("tipo", tipo);
        datos.addProperty("usuario", usuario);
        datos.addProperty("clave", clave);
        datos.addProperty("equipo", nombreEquipo());
        Respuesta respuesta = solicitar("POST", "/autenticacion/login", datos, null);
        if (respuesta.token == null || respuesta.token.isBlank()) {
            throw new ErrorServicioModelo(null, "El servidor no devolvio el token de sesion.");
        }
        try {
            sesion = new SesionModelo(respuesta.token, Instant.parse(respuesta.expiraEn), respuesta.codigoEmpleado,
                    respuesta.nombreEmpleado, respuesta.codigoSucursal, respuesta.sucursal, respuesta.rol,
                    respuesta.codigoCliente);
        } catch (DateTimeParseException | NullPointerException ex) {
            throw new ErrorServicioModelo("El servidor devolvio una expiracion de sesion invalida.", ex);
        }
        return sesion;
    }

    /**
     * Invalida el token en el servidor (RF-02). La sesión local se elimina siempre; si el token ya
     * había caducado (AUTH-003) no se considera error.
     */
    public void cerrarSesion() {
        if (sesion == null) {
            return;
        }
        String token = sesion.getToken();
        sesion = null;
        try {
            solicitar("POST", "/autenticacion/cerrar-sesion", null, token);
        } catch (ErrorServicioModelo ex) {
            if (!ex.requiereNuevoLogin()) {
                throw ex;
            }
        }
    }

    // ---------------------------------------------------------------- Consultas

    public CuentaModelo consultarCuenta(String cuenta) {
        ContratoRESTEureka.DatosCuenta datos = get("/cuentas/" + segmento(cuenta)).cuenta;
        if (datos == null) {
            throw new ErrorServicioModelo(null, "El servidor no devolvio los datos de la cuenta.");
        }
        return aCuenta(datos);
    }

    /** Una cuenta sin movimientos devuelve una lista vacía. */
    public List<MovimientoModelo> consultarMovimientos(String cuenta) {
        List<MovimientoModelo> movimientos = new ArrayList<>();
        for (ContratoRESTEureka.DatosMovimiento m : lista(get("/cuentas/" + segmento(cuenta) + "/movimientos").movimientos)) {
            movimientos.add(new MovimientoModelo(m.numero == null ? 0 : m.numero, m.fecha, m.tipo, m.accion,
                    m.importe, m.cuentaReferencia));
        }
        return List.copyOf(movimientos);
    }

    /** RF-08 (cliente): sus cuentas y el total por moneda de las activas. */
    public MisCuentasModelo listarMisCuentas() {
        Respuesta respuesta = get("/cuentas/mias");
        List<CuentaModelo> cuentas = lista(respuesta.cuentas).stream().map(ClienteRESTEureka::aCuenta).toList();
        Map<String, BigDecimal> totales = new LinkedHashMap<>();
        for (ContratoRESTEureka.DatosTotalMoneda t : lista(respuesta.totales)) {
            totales.put(t.moneda, t.total);
        }
        return new MisCuentasModelo(cuentas, totales);
    }

    // ---------------------------------------------------------------- Transacciones

    public ResultadoTransaccionModelo depositar(String cuenta, BigDecimal importe) {
        JsonObject datos = new JsonObject();
        datos.addProperty("cuenta", cuenta);
        datos.addProperty("importe", importe);
        return aResultado(post("/transacciones/depositos", datos));
    }

    public ResultadoTransaccionModelo retirar(String cuenta, BigDecimal importe) {
        JsonObject datos = new JsonObject();
        datos.addProperty("cuenta", cuenta);
        datos.addProperty("importe", importe);
        return aResultado(post("/transacciones/retiros", datos));
    }

    public ResultadoTransaccionModelo transferir(String cuentaOrigen, String cuentaDestino, BigDecimal importe) {
        JsonObject datos = new JsonObject();
        datos.addProperty("cuentaOrigen", cuentaOrigen);
        datos.addProperty("cuentaDestino", cuentaDestino);
        datos.addProperty("importe", importe);
        return aResultado(post("/transacciones/transferencias", datos));
    }

    // ---------------------------------------------------------------- Conversión (RF-09, RF-10)

    public ConversionModelo convertir(BigDecimal importe, String monedaOrigen, String monedaDestino) {
        ContratoRESTEureka.DatosConversion c = get("/conversion?importe=" + parametro(importe)
                + "&origen=" + parametro(monedaOrigen) + "&destino=" + parametro(monedaDestino)).conversion;
        return new ConversionModelo(c.importe, c.monedaOrigen, c.monedaDestino, c.tasa, c.fechaTasa,
                c.importeConvertido, c.proveedor, Boolean.TRUE.equals(c.desdeCache), c.advertencia);
    }

    public SaldosConvertidosModelo convertirSaldos(String monedaDestino) {
        Respuesta respuesta = get("/conversion/saldos?destino=" + parametro(monedaDestino));
        List<SaldosConvertidosModelo.SaldoConvertido> saldos = new ArrayList<>();
        for (ContratoRESTEureka.DatosSaldoConvertido d : lista(respuesta.saldosConvertidos)) {
            saldos.add(new SaldosConvertidosModelo.SaldoConvertido(d.cuenta, d.moneda, d.saldo, d.saldoConvertido));
        }
        return new SaldosConvertidosModelo(monedaDestino, saldos, respuesta.totalConvertido, respuesta.advertencia);
    }

    // ---------------------------------------------------------------- Agencias (RF-11, RF-12)

    public List<AgenciaModelo> listarAgencias() {
        return lista(get("/agencias").agencias).stream().map(ClienteRESTEureka::aAgencia).toList();
    }

    public RutaModelo calcularRuta(String codigoAgencia, BigDecimal latitud, BigDecimal longitud) {
        ContratoRESTEureka.DatosRuta r = get("/agencias/" + segmento(codigoAgencia) + "/ruta?lat="
                + parametro(latitud) + "&lon=" + parametro(longitud)).ruta;
        List<RutaModelo.Alternativa> alternativas = new ArrayList<>();
        for (ContratoRESTEureka.DatosAlternativa a : lista(r.alternativas)) {
            List<RutaModelo.Paso> pasos = lista(a.pasos).stream()
                    .map(p -> new RutaModelo.Paso(p.instruccion, p.distanciaMetros)).toList();
            // el escritorio dibuja la ruta en el mapa: necesita los puntos, no solo cuántos son
            List<RutaModelo.Punto> puntos = lista(a.puntos).stream()
                    .map(p -> new RutaModelo.Punto(p.latitud, p.longitud)).toList();
            alternativas.add(new RutaModelo.Alternativa(a.distanciaMetros, a.duracionSegundos, puntos, pasos));
        }
        return new RutaModelo(aAgencia(r.agencia), r.latitudOrigen, r.longitudOrigen, alternativas, r.indiceMasRapida,
                r.indiceMasCorta, r.proveedor);
    }

    // ---------------------------------------------------------------- Comercios y QR (RF-13, RF-14)

    public List<EstablecimientoModelo> listarEstablecimientos() {
        return lista(get("/comercios").establecimientos).stream().map(ClienteRESTEureka::aEstablecimiento).toList();
    }

    public CodigoQRModelo generarQR(long idEstablecimiento) {
        return aQR(post("/comercios/" + idEstablecimiento + "/qr", null).qr);
    }

    public CodigoQRModelo cambiarEstadoQR(long idQr, String estado) {
        JsonObject datos = new JsonObject();
        datos.addProperty("estado", estado);
        return aQR(solicitar("PUT", "/qr/" + idQr + "/estado", datos, tokenActivo()).qr);
    }

    /** PNG del QR (decodificado del base64 que envía el servidor). */
    public byte[] obtenerImagenQR(long idQr) {
        return Base64.getDecoder().decode(get("/qr/" + idQr + "/imagen").imagenQR);
    }

    // ---------------------------------------------------------------- Pagos con QR (RF-15 a RF-19)

    public QRValidadoModelo validarQR(String contenido) {
        JsonObject datos = new JsonObject();
        datos.addProperty("contenido", contenido);
        Respuesta respuesta = post("/pagos/validar", datos);
        return new QRValidadoModelo(aQR(respuesta.qr), aEstablecimiento(respuesta.establecimiento));
    }

    /** claveIdempotencia: la misma en los reintentos de un mismo pago. */
    public PagoModelo pagarQR(String tokenQR, String cuentaOrigen, BigDecimal importe, String claveIdempotencia) {
        JsonObject datos = new JsonObject();
        datos.addProperty("tokenQR", tokenQR);
        datos.addProperty("cuentaOrigen", cuentaOrigen);
        datos.addProperty("importe", importe);
        datos.addProperty("claveIdempotencia", claveIdempotencia);
        return aPago(post("/pagos", datos).pago);
    }

    public PagoModelo consultarComprobante(String referencia) {
        return aPago(get("/pagos/" + segmento(referencia)).pago);
    }

    public List<PagoModelo> historialPagos() {
        return lista(get("/pagos").pagos).stream().map(ClienteRESTEureka::aPago).toList();
    }

    public CobrosModelo cobrosRecibidos() {
        ContratoRESTEureka.DatosResumenCobros c = get("/cobros").cobros;
        return new CobrosModelo(c.cantidad, c.total,
                lista(c.establecimientos).stream().map(ClienteRESTEureka::aEstablecimiento).toList(),
                lista(c.pagos).stream().map(ClienteRESTEureka::aPago).toList());
    }

    // ---------------------------------------------------------------- JSON -> modelo

    private static CuentaModelo aCuenta(ContratoRESTEureka.DatosCuenta d) {
        return new CuentaModelo(d.codigo, d.titular, d.moneda, d.saldo, d.estado, d.sucursal, d.fechaCreacion);
    }

    private static AgenciaModelo aAgencia(ContratoRESTEureka.DatosAgencia a) {
        return new AgenciaModelo(a.codigo, a.nombre, a.direccion, a.ciudad, a.telefono, a.horario, a.servicios,
                a.latitud, a.longitud);
    }

    private static CodigoQRModelo aQR(ContratoRESTEureka.DatosCodigoQR q) {
        return q == null ? null : new CodigoQRModelo(q.id, q.idEstablecimiento, q.token, q.contenido, q.estado,
                q.fechaExpiracion, q.expirado);
    }

    private static EstablecimientoModelo aEstablecimiento(ContratoRESTEureka.DatosEstablecimiento e) {
        return new EstablecimientoModelo(e.id, e.nombre, e.ruc, e.direccion, e.cuentaReceptora, e.moneda, e.estado,
                lista(e.codigos).stream().map(ClienteRESTEureka::aQR).toList(), e.cobros, e.totalCobrado);
    }

    private static PagoModelo aPago(ContratoRESTEureka.DatosPago p) {
        return new PagoModelo(p.referencia, p.fechaPago, p.cliente, p.cuentaOrigen, p.nombreEstablecimiento,
                p.cuentaDestino, p.importe, p.moneda, p.estado, p.movDebito, p.movCredito);
    }

    private static <T> List<T> lista(List<T> valores) {
        return valores == null ? List.of() : valores;
    }

    private static ResultadoTransaccionModelo aResultado(Respuesta respuesta) {
        return new ResultadoTransaccionModelo(respuesta.mensaje, respuesta.nuevoSaldo, respuesta.numeroMovimiento,
                respuesta.numeroMovimientoDestino);
    }

    // ---------------------------------------------------------------- HTTP

    private String tokenActivo() {
        if (sesion == null) {
            throw new ErrorServicioModelo(SESION_INVALIDA, "Debe iniciar sesion.");
        }
        return sesion.getToken();
    }

    private Respuesta get(String ruta) {
        return solicitar("GET", ruta, null, tokenActivo());
    }

    private Respuesta post(String ruta, JsonObject cuerpo) {
        return solicitar("POST", ruta, cuerpo, tokenActivo());
    }

    /**
     * Envía la petición (con el token si no es null) y traduce el resultado: un estado distinto de
     * 2xx trae el JSON de error {estado, codigo, mensaje}; una falla de red es un error de
     * comunicación con el servidor (sin código).
     */
    private Respuesta solicitar(String metodo, String ruta, JsonObject cuerpo, String token) {
        HttpRequest.Builder peticion = HttpRequest.newBuilder(URI.create(baseUrl + ruta))
                .timeout(TIEMPO_RESPUESTA)
                .header("Accept", TIPO_JSON);
        if (token != null) {
            peticion.header("Authorization", "Bearer " + token);
        }
        if (cuerpo != null) {
            peticion.header("Content-Type", TIPO_JSON + "; charset=UTF-8")
                    .method(metodo, HttpRequest.BodyPublishers.ofString(cuerpo.toString(), StandardCharsets.UTF_8));
        } else {
            peticion.method(metodo, HttpRequest.BodyPublishers.noBody());
        }

        final HttpResponse<String> respuesta;
        try {
            respuesta = http.send(peticion.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ErrorServicioModelo("La peticion al servidor fue interrumpida.", ex);
        } catch (IOException ex) {
            throw new ErrorServicioModelo("No se pudo conectar con " + baseUrl
                    + ". Verifique que Payara este activo.", ex);
        }

        Respuesta json = leerJson(respuesta.body());
        int estado = respuesta.statusCode();
        if (estado < 200 || estado >= 300) {
            String codigo = json != null ? json.codigo : null;
            if (SESION_INVALIDA.equals(codigo)) {
                sesion = null;
            }
            throw new ErrorServicioModelo(codigo, json != null && json.mensaje != null ? json.mensaje
                    : "Error HTTP " + estado + ".");
        }
        if (json == null || !ESTADO_OK.equals(json.estado)) {
            throw new ErrorServicioModelo(null, "El servidor devolvio una respuesta inesperada.");
        }
        return json;
    }

    private static Respuesta leerJson(String cuerpo) {
        try {
            return GSON.fromJson(cuerpo, Respuesta.class);
        } catch (JsonParseException | IllegalStateException ex) {
            return null;
        }
    }

    // Segmento de ruta (cuenta, agencia, referencia): se codifica para no alterar la ruta
    private static String segmento(String valor) {
        return URLEncoder.encode(valor == null ? "" : valor, StandardCharsets.UTF_8).replace("+", "%20");
    }

    private static String parametro(Object valor) {
        if (valor == null) {
            return "";
        }
        String texto = valor instanceof BigDecimal d ? d.toPlainString() : valor.toString();
        return URLEncoder.encode(texto, StandardCharsets.UTF_8);
    }

    // Nombre del equipo que el servidor guarda en logsession (RF-01)
    private static String nombreEquipo() {
        String equipo = System.getenv("COMPUTERNAME");
        if (equipo != null && !equipo.isBlank()) {
            return equipo;
        }
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (IOException ex) {
            return null;
        }
    }
}
