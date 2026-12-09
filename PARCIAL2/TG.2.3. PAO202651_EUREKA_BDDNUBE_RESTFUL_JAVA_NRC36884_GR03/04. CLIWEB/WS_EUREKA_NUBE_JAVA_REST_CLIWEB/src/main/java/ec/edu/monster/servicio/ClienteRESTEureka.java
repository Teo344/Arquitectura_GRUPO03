package ec.edu.monster.servicio;

import ec.edu.monster.modelo.AgenciaModelo;
import ec.edu.monster.modelo.AlternativaModelo;
import ec.edu.monster.modelo.CobrosModelo;
import ec.edu.monster.modelo.CodigoQRModelo;
import ec.edu.monster.modelo.ConversionModelo;
import ec.edu.monster.modelo.CuentaModelo;
import ec.edu.monster.modelo.ErrorServicioModelo;
import ec.edu.monster.modelo.EstablecimientoModelo;
import ec.edu.monster.modelo.MisCuentasModelo;
import ec.edu.monster.modelo.MovimientoModelo;
import ec.edu.monster.modelo.PagoModelo;
import ec.edu.monster.modelo.PasoModelo;
import ec.edu.monster.modelo.PuntoModelo;
import ec.edu.monster.modelo.QRValidadoModelo;
import ec.edu.monster.modelo.ResultadoTransaccionModelo;
import ec.edu.monster.modelo.RutaModelo;
import ec.edu.monster.modelo.SaldoConvertidoModelo;
import ec.edu.monster.modelo.SaldosConvertidosModelo;
import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.modelo.TotalMonedaModelo;
import ec.edu.monster.servicio.ContratoRESTEureka.Respuesta;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URI;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/** Cliente HTTP REST; sesión por navegador y mapeo al modelo MVC. */
public class ClienteRESTEureka {

    private static final String ARCHIVO_CONFIGURACION = "/servidor.properties";
    private static final String PROPIEDAD_URL = "servidor.url";
    private static final String ESTADO_OK = "OK";
    private static final String SESION_INVALIDA = "AUTH-003";

    private static final int TIEMPO_CONEXION_MS = 8000;
    // Conversión y rutas consultan APIs externas desde el servidor: se da más margen que en TG.1.1
    private static final int TIEMPO_RESPUESTA_MS = 30000;

    private final String baseUrl;
    private SesionModelo sesion;

    public ClienteRESTEureka() {
        this.baseUrl = obtenerBaseConfigurada();
    }

    // -Dservidor.url tiene prioridad sobre servidor.properties (RNF-010)
    private static String obtenerBaseConfigurada() {
        String base = System.getProperty(PROPIEDAD_URL);
        if (base == null || base.isBlank()) {
            Properties propiedades = new Properties();
            try (InputStream entrada = ClienteRESTEureka.class.getResourceAsStream(ARCHIVO_CONFIGURACION)) {
                if (entrada == null) {
                    throw new IllegalStateException("No se encontró el archivo " + ARCHIVO_CONFIGURACION + ".");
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

    // ---------------------------------------------------------------- Autenticación (RF-01, RF-02)

    /**
     * tipo: CAJERO o CLIENTE. equipo es el que el servidor guarda en logsession: en la web, la
     * dirección del navegador, no la del servidor de Payara.
     */
    public SesionModelo iniciarSesion(String tipo, String usuario, String clave, String equipo) {
        sesion = null;
        Respuesta respuesta = solicitar("POST", "/autenticacion/login", null, json("tipo", tipo, "usuario", usuario, "clave", clave, "equipo", equipo));
        if (respuesta.token == null || respuesta.token.isBlank()) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió el token de sesión.");
        }
        try {
            sesion = new SesionModelo(respuesta.token, Instant.parse(respuesta.expiraEn), respuesta.codigoEmpleado,
                    respuesta.nombreEmpleado, respuesta.codigoSucursal, respuesta.sucursal, respuesta.rol,
                    respuesta.codigoCliente);
        } catch (DateTimeParseException | NullPointerException ex) {
            throw new ErrorServicioModelo("El servidor devolvió una expiración de sesión inválida.", ex);
        }
        return sesion;
    }

    /**
     * Invalida el token en el servidor (RF-02). La sesión local se elimina siempre; si el token
     * ya había caducado (AUTH-003) no se considera error.
     */
    public void cerrarSesion() {
        if (sesion == null) {
            return;
        }
        String token = sesion.getToken();
        sesion = null;
        try {
            solicitar("POST", "/autenticacion/cerrar-sesion", token, null);
        } catch (ErrorServicioModelo ex) {
            if (!ex.requiereNuevoLogin()) {
                throw ex;
            }
        }
    }

    // ---------------------------------------------------------------- Cuentas (RF-03, RF-04, RF-08)

    public CuentaModelo consultarCuenta(String cuenta) {
        String token = tokenActivo();
        ContratoRESTEureka.DatosCuenta datos = solicitar("GET", "/cuentas/" + cod(cuenta), token, null).cuenta;
        if (datos == null) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió los datos de la cuenta.");
        }
        return aCuenta(datos);
    }

    /** Una cuenta sin movimientos devuelve una lista vacía. */
    public List<MovimientoModelo> consultarMovimientos(String cuenta) {
        String token = tokenActivo();
        List<ContratoRESTEureka.DatosMovimiento> datos
                = solicitar("GET", "/cuentas/" + cod(cuenta) + "/movimientos", token, null).movimientos;
        List<MovimientoModelo> movimientos = new ArrayList<>();
        for (ContratoRESTEureka.DatosMovimiento movimiento : lista(datos)) {
            movimientos.add(new MovimientoModelo(movimiento.numero == null ? 0 : movimiento.numero,
                    movimiento.fecha, movimiento.tipo, movimiento.accion, movimiento.importe,
                    movimiento.cuentaReferencia));
        }
        return List.copyOf(movimientos);
    }

    /** RF-08 (cliente): sus cuentas y el total por moneda de las activas. */
    public MisCuentasModelo listarMisCuentas() {
        String token = tokenActivo();
        Respuesta respuesta = solicitar("GET", "/cuentas/mias", token, null);
        List<CuentaModelo> cuentas = lista(respuesta.cuentas).stream().map(ClienteRESTEureka::aCuenta).toList();
        List<TotalMonedaModelo> totales = lista(respuesta.totales).stream()
                .map(t -> new TotalMonedaModelo(t.moneda, t.total)).toList();
        return new MisCuentasModelo(cuentas, totales);
    }

    // ---------------------------------------------------------------- Transacciones (RF-05 a RF-07)

    public ResultadoTransaccionModelo depositar(String cuenta, BigDecimal importe) {
        String token = tokenActivo();
        return aResultado(solicitar("POST", "/transacciones/depositos", token, json("cuenta", cuenta, "importe", importe)));
    }

    public ResultadoTransaccionModelo retirar(String cuenta, BigDecimal importe) {
        String token = tokenActivo();
        return aResultado(solicitar("POST", "/transacciones/retiros", token, json("cuenta", cuenta, "importe", importe)));
    }

    public ResultadoTransaccionModelo transferir(String cuentaOrigen, String cuentaDestino, BigDecimal importe) {
        String token = tokenActivo();
        return aResultado(solicitar("POST", "/transacciones/transferencias", token, json("cuentaOrigen", cuentaOrigen, "cuentaDestino", cuentaDestino, "importe", importe)));
    }

    // ---------------------------------------------------------------- Conversión (RF-09, RF-10)

    public ConversionModelo convertir(BigDecimal importe, String monedaOrigen, String monedaDestino) {
        String token = tokenActivo();
        ContratoRESTEureka.DatosConversion c = solicitar("GET", "/conversion?importe=" + cod(importe) + "&origen=" + cod(monedaOrigen) + "&destino=" + cod(monedaDestino), token, null).conversion;
        if (c == null) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió la conversión.");
        }
        return new ConversionModelo(c.importe, c.monedaOrigen, c.monedaDestino, c.tasa, c.fechaTasa,
                c.importeConvertido, c.proveedor, Boolean.TRUE.equals(c.desdeCache), c.advertencia);
    }

    public SaldosConvertidosModelo convertirSaldos(String monedaDestino) {
        String token = tokenActivo();
        Respuesta respuesta = solicitar("GET", "/conversion/saldos?destino=" + cod(monedaDestino), token, null);
        List<SaldoConvertidoModelo> saldos = lista(respuesta.saldosConvertidos).stream()
                .map(d -> new SaldoConvertidoModelo(d.cuenta, d.moneda, d.saldo, d.monedaDestino, d.saldoConvertido,
                        d.tasa)).toList();
        return new SaldosConvertidosModelo(monedaDestino, saldos, respuesta.totalConvertido, respuesta.advertencia);
    }

    // ---------------------------------------------------------------- Agencias (RF-11, RF-12)

    public List<AgenciaModelo> listarAgencias() {
        String token = tokenActivo();
        return lista(solicitar("GET", "/agencias", token, null).agencias).stream()
                .map(ClienteRESTEureka::aAgencia).toList();
    }

    public RutaModelo calcularRuta(String codigoAgencia, BigDecimal latitud, BigDecimal longitud) {
        String token = tokenActivo();
        ContratoRESTEureka.DatosRuta r = solicitar("GET", "/agencias/" + cod(codigoAgencia) + "/ruta?lat=" + cod(latitud) + "&lon=" + cod(longitud), token, null).ruta;
        if (r == null) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió la ruta.");
        }
        List<AlternativaModelo> alternativas = new ArrayList<>();
        for (ContratoRESTEureka.DatosAlternativa a : lista(r.alternativas)) {
            List<PuntoModelo> puntos = lista(a.puntos).stream()
                    .map(p -> new PuntoModelo(p.latitud, p.longitud)).toList();
            List<PasoModelo> pasos = lista(a.pasos).stream()
                    .map(p -> new PasoModelo(p.instruccion, p.distanciaMetros)).toList();
            alternativas.add(new AlternativaModelo(a.distanciaMetros, a.duracionSegundos, puntos, pasos));
        }
        return new RutaModelo(r.agencia == null ? null : aAgencia(r.agencia), r.latitudOrigen, r.longitudOrigen,
                r.proveedor, r.indiceMasRapida, r.indiceMasCorta, List.copyOf(alternativas));
    }

    // ---------------------------------------------------------------- Comercios y QR (RF-13, RF-14)

    public List<EstablecimientoModelo> listarEstablecimientos() {
        String token = tokenActivo();
        return lista(solicitar("GET", "/comercios", token, null).establecimientos).stream()
                .map(ClienteRESTEureka::aEstablecimiento).toList();
    }

    public CodigoQRModelo generarQR(long idEstablecimiento) {
        String token = tokenActivo();
        return aQR(solicitar("POST", "/comercios/" + idEstablecimiento + "/qr", token, null).qr);
    }

    /** estado: ACTIVO o INACTIVO. */
    public CodigoQRModelo cambiarEstadoQR(long idQr, String estado) {
        String token = tokenActivo();
        return aQR(solicitar("PUT", "/qr/" + idQr + "/estado", token, json("estado", estado)).qr);
    }

    /** PNG de 300×300 en base64, tal como lo envía el servidor (la vista lo muestra en un img). */
    public String obtenerImagenQR(long idQr) {
        String token = tokenActivo();
        String imagen = solicitar("GET", "/qr/" + idQr + "/imagen", token, null).imagenQR;
        if (imagen == null || imagen.isBlank()) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió la imagen del código QR.");
        }
        return imagen;
    }

    // ---------------------------------------------------------------- Pagos con QR (RF-15 a RF-19)

    /** contenido: el texto completo del QR (EUREKABANK|PAY|...) o solo su token. */
    public QRValidadoModelo validarQR(String contenido) {
        String token = tokenActivo();
        Respuesta respuesta = solicitar("POST", "/pagos/validar", token, json("contenido", contenido));
        if (respuesta.qr == null || respuesta.establecimiento == null) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió el comercio del código QR.");
        }
        return new QRValidadoModelo(aQR(respuesta.qr), aEstablecimiento(respuesta.establecimiento));
    }

    /** claveIdempotencia: la misma en los reintentos de un mismo pago; el servidor no cobra dos veces. */
    public PagoModelo pagarQR(String tokenQR, String cuentaOrigen, BigDecimal importe, String claveIdempotencia) {
        String token = tokenActivo();
        return aPago(solicitar("POST", "/pagos", token, json("tokenQR", tokenQR, "cuentaOrigen", cuentaOrigen, "importe", importe, "claveIdempotencia", claveIdempotencia)).pago);
    }

    public PagoModelo consultarComprobante(String referencia) {
        String token = tokenActivo();
        return aPago(solicitar("GET", "/pagos/" + cod(referencia), token, null).pago);
    }

    /** Pagos del cliente, el más reciente primero. */
    public List<PagoModelo> historialPagos() {
        String token = tokenActivo();
        return lista(solicitar("GET", "/pagos", token, null).pagos).stream()
                .map(ClienteRESTEureka::aPago).toList();
    }

    public CobrosModelo cobrosRecibidos() {
        String token = tokenActivo();
        ContratoRESTEureka.DatosResumenCobros c = solicitar("GET", "/cobros", token, null).cobros;
        if (c == null) {
            return new CobrosModelo(0, BigDecimal.ZERO, List.of(), List.of());
        }
        return new CobrosModelo(c.cantidad, c.total,
                lista(c.establecimientos).stream().map(ClienteRESTEureka::aEstablecimiento).toList(),
                lista(c.pagos).stream().map(ClienteRESTEureka::aPago).toList());
    }

    // ---------------------------------------------------------------- Conversión de datos del contrato

    private static CuentaModelo aCuenta(ContratoRESTEureka.DatosCuenta d) {
        return new CuentaModelo(d.codigo, d.titular, d.moneda, d.saldo, d.estado, d.sucursal, d.fechaCreacion);
    }

    private static AgenciaModelo aAgencia(ContratoRESTEureka.DatosAgencia a) {
        return new AgenciaModelo(a.codigo, a.nombre, a.direccion, a.ciudad, a.telefono, a.correo, a.latitud,
                a.longitud, a.horario, a.servicios);
    }

    private static CodigoQRModelo aQR(ContratoRESTEureka.DatosCodigoQR q) {
        if (q == null) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió el código QR.");
        }
        return new CodigoQRModelo(q.id, q.idEstablecimiento, q.token, q.contenido, q.estado, q.fechaCreacion,
                q.fechaExpiracion, q.expirado);
    }

    private static EstablecimientoModelo aEstablecimiento(ContratoRESTEureka.DatosEstablecimiento e) {
        return new EstablecimientoModelo(e.id, e.nombre, e.ruc, e.direccion, e.telefono, e.correo,
                e.cuentaReceptora, e.moneda, e.estado, lista(e.codigos).stream().map(ClienteRESTEureka::aQR).toList(),
                e.cobros, e.totalCobrado);
    }

    private static PagoModelo aPago(ContratoRESTEureka.DatosPago p) {
        if (p == null) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió el comprobante del pago.");
        }
        return new PagoModelo(p.referencia, p.fechaPago, p.codigoCliente, p.cliente, p.cuentaOrigen,
                p.idEstablecimiento, p.nombreEstablecimiento, p.cuentaDestino, p.token, p.importe, p.moneda,
                p.estado, p.movDebito, p.movCredito);
    }

    private static ResultadoTransaccionModelo aResultado(Respuesta respuesta) {
        return new ResultadoTransaccionModelo(respuesta.mensaje, respuesta.nuevoSaldo, respuesta.numeroMovimiento,
                respuesta.numeroMovimientoDestino);
    }

    private static <T> List<T> lista(List<T> valores) {
        return valores == null ? List.of() : valores;
    }

    // ---------------------------------------------------------------- Soporte

    private String tokenActivo() {
        if (sesion == null) {
            throw new ErrorServicioModelo(SESION_INVALIDA, "Debe iniciar sesión.");
        }
        return sesion.getToken();
    }


    private static final com.google.gson.Gson GSON = new com.google.gson.Gson();
    private final java.net.http.HttpClient http = java.net.http.HttpClient.newBuilder()
            .version(java.net.http.HttpClient.Version.HTTP_1_1)
            .connectTimeout(java.time.Duration.ofSeconds(8))
            .followRedirects(java.net.http.HttpClient.Redirect.NEVER).build();

    private Respuesta solicitar(String metodo, String ruta, String token, com.google.gson.JsonObject datos) {
        var b = java.net.http.HttpRequest.newBuilder(URI.create(baseUrl + ruta))
                .timeout(java.time.Duration.ofSeconds(30)).header("Accept", "application/json");
        if (token != null) b.header("Authorization", "Bearer " + token);
        if (datos != null) b.header("Content-Type", "application/json; charset=UTF-8");
        b.method(metodo, datos == null ? java.net.http.HttpRequest.BodyPublishers.noBody()
                : java.net.http.HttpRequest.BodyPublishers.ofString(datos.toString(), java.nio.charset.StandardCharsets.UTF_8));
        try {
            var r = http.send(b.build(), java.net.http.HttpResponse.BodyHandlers.ofString(java.nio.charset.StandardCharsets.UTF_8));
            Respuesta d;
            try { d = GSON.fromJson(r.body(), Respuesta.class); }
            catch (com.google.gson.JsonParseException ex) { throw new ErrorServicioModelo(null, "Respuesta no JSON del servidor (HTTP " + r.statusCode() + ")."); }
            if (d == null) throw new ErrorServicioModelo(null, "Respuesta vacía del servidor (HTTP " + r.statusCode() + ").");
            if (r.statusCode() < 200 || r.statusCode() >= 300 || !ESTADO_OK.equals(d.estado)) {
                ErrorServicioModelo error = new ErrorServicioModelo(d.codigo, d.mensaje == null ? "Error HTTP " + r.statusCode() : d.mensaje);
                if (error.requiereNuevoLogin()) sesion = null;
                throw error;
            }
            return d;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ErrorServicioModelo("Solicitud interrumpida.", ex);
        } catch (IOException ex) {
            throw new ErrorServicioModelo("No se pudo conectar con el servidor REST.", ex);
        }
    }
    private static String cod(Object valor) {
        return java.net.URLEncoder.encode(valor == null ? "" : valor.toString(), java.nio.charset.StandardCharsets.UTF_8).replace("+", "%20");
    }
    private static com.google.gson.JsonObject json(Object... pares) {
        var d = new com.google.gson.JsonObject();
        for (int i=0; i<pares.length; i+=2) d.add((String)pares[i], GSON.toJsonTree(pares[i+1]));
        return d;
    }
}
