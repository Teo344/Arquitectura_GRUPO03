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
import ec.edu.monster.servicio.ContratoWSEureka.Respuesta;
import jakarta.xml.soap.Detail;
import jakarta.xml.ws.BindingProvider;
import jakarta.xml.ws.Service;
import jakarta.xml.ws.WebServiceException;
import jakarta.xml.ws.soap.SOAPFaultException;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URI;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.function.Supplier;
import javax.xml.namespace.QName;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Única capa que conoce SOAP: crea los puertos de los seis servicios de WS_EUREKA_NUBE_JAVA_SOAP
 * (AutenticacionWS, CuentaWS, TransaccionWS, ConversionWS, AgenciaWS y PagoQRWS), guarda la
 * sesión activa y convierte las respuestas y los SOAP Fault en objetos del modelo. Nunca se
 * conecta a la base de datos. En la web hay una instancia por sesión del navegador (HttpSession).
 */
public class ClienteWSEureka {

    private static final String ARCHIVO_CONFIGURACION = "/servidor.properties";
    private static final String PROPIEDAD_URL = "servidor.url";
    private static final String ESTADO_OK = "OK";
    private static final String SESION_INVALIDA = "AUTH-003";

    private static final int TIEMPO_CONEXION_MS = 8000;
    // Conversión y rutas consultan APIs externas desde el servidor: se da más margen que en TG.1.1
    private static final int TIEMPO_RESPUESTA_MS = 30000;

    private final String baseUrl;
    private final ContratoWSEureka.Autenticacion puertoAutenticacion;
    private final ContratoWSEureka.Cuenta puertoCuenta;
    private final ContratoWSEureka.Transaccion puertoTransaccion;
    private final ContratoWSEureka.Conversion puertoConversion;
    private final ContratoWSEureka.Agencia puertoAgencia;
    private final ContratoWSEureka.PagoQR puertoPagoQR;
    private SesionModelo sesion;

    public ClienteWSEureka() {
        this.baseUrl = obtenerBaseConfigurada();
        this.puertoAutenticacion = crearPuerto("AutenticacionWS", ContratoWSEureka.Autenticacion.class);
        this.puertoCuenta = crearPuerto("CuentaWS", ContratoWSEureka.Cuenta.class);
        this.puertoTransaccion = crearPuerto("TransaccionWS", ContratoWSEureka.Transaccion.class);
        this.puertoConversion = crearPuerto("ConversionWS", ContratoWSEureka.Conversion.class);
        this.puertoAgencia = crearPuerto("AgenciaWS", ContratoWSEureka.Agencia.class);
        this.puertoPagoQR = crearPuerto("PagoQRWS", ContratoWSEureka.PagoQR.class);
    }

    // -Dservidor.url tiene prioridad sobre servidor.properties (RNF-010)
    private static String obtenerBaseConfigurada() {
        String base = System.getProperty(PROPIEDAD_URL);
        if (base == null || base.isBlank()) {
            Properties propiedades = new Properties();
            try (InputStream entrada = ClienteWSEureka.class.getResourceAsStream(ARCHIVO_CONFIGURACION)) {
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

    private <T> T crearPuerto(String servicio, Class<T> contrato) {
        String endpoint = baseUrl + "/" + servicio;
        try {
            Service servicioSoap = Service.create(URI.create(endpoint + "?wsdl").toURL(),
                    new QName(ContratoWSEureka.ESPACIO_NOMBRES, servicio));
            T puerto = servicioSoap.getPort(new QName(ContratoWSEureka.ESPACIO_NOMBRES, servicio + "Port"), contrato);
            Map<String, Object> contexto = ((BindingProvider) puerto).getRequestContext();
            contexto.put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, endpoint);
            contexto.put("com.sun.xml.ws.connect.timeout", TIEMPO_CONEXION_MS);
            contexto.put("com.sun.xml.ws.request.timeout", TIEMPO_RESPUESTA_MS);
            return puerto;
        } catch (IOException | WebServiceException ex) {
            throw new ErrorServicioModelo("No se pudo conectar con " + endpoint
                    + ". Verifique que el servidor esté desplegado en Payara.", ex);
        }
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
        Respuesta respuesta = invocar(() -> puertoAutenticacion.iniciarSesion(tipo, usuario, clave, equipo));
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
            invocar(() -> puertoAutenticacion.cerrarSesion(token));
        } catch (ErrorServicioModelo ex) {
            if (!ex.requiereNuevoLogin()) {
                throw ex;
            }
        }
    }

    // ---------------------------------------------------------------- Cuentas (RF-03, RF-04, RF-08)

    public CuentaModelo consultarCuenta(String cuenta) {
        String token = tokenActivo();
        ContratoWSEureka.DatosCuenta datos = invocar(() -> puertoCuenta.consultarCuenta(token, cuenta)).cuenta;
        if (datos == null) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió los datos de la cuenta.");
        }
        return aCuenta(datos);
    }

    /** Una cuenta sin movimientos devuelve una lista vacía. */
    public List<MovimientoModelo> consultarMovimientos(String cuenta) {
        String token = tokenActivo();
        List<ContratoWSEureka.DatosMovimiento> datos
                = invocar(() -> puertoCuenta.consultarMovimientos(token, cuenta)).movimientos;
        List<MovimientoModelo> movimientos = new ArrayList<>();
        for (ContratoWSEureka.DatosMovimiento movimiento : lista(datos)) {
            movimientos.add(new MovimientoModelo(movimiento.numero == null ? 0 : movimiento.numero,
                    movimiento.fecha, movimiento.tipo, movimiento.accion, movimiento.importe,
                    movimiento.cuentaReferencia));
        }
        return List.copyOf(movimientos);
    }

    /** RF-08 (cliente): sus cuentas y el total por moneda de las activas. */
    public MisCuentasModelo listarMisCuentas() {
        String token = tokenActivo();
        Respuesta respuesta = invocar(() -> puertoCuenta.listarMisCuentas(token));
        List<CuentaModelo> cuentas = lista(respuesta.cuentas).stream().map(ClienteWSEureka::aCuenta).toList();
        List<TotalMonedaModelo> totales = lista(respuesta.totales).stream()
                .map(t -> new TotalMonedaModelo(t.moneda, t.total)).toList();
        return new MisCuentasModelo(cuentas, totales);
    }

    // ---------------------------------------------------------------- Transacciones (RF-05 a RF-07)

    public ResultadoTransaccionModelo depositar(String cuenta, BigDecimal importe) {
        String token = tokenActivo();
        return aResultado(invocar(() -> puertoTransaccion.depositar(token, cuenta, importe)));
    }

    public ResultadoTransaccionModelo retirar(String cuenta, BigDecimal importe) {
        String token = tokenActivo();
        return aResultado(invocar(() -> puertoTransaccion.retirar(token, cuenta, importe)));
    }

    public ResultadoTransaccionModelo transferir(String cuentaOrigen, String cuentaDestino, BigDecimal importe) {
        String token = tokenActivo();
        return aResultado(invocar(() -> puertoTransaccion.transferir(token, cuentaOrigen, cuentaDestino, importe)));
    }

    // ---------------------------------------------------------------- Conversión (RF-09, RF-10)

    public ConversionModelo convertir(BigDecimal importe, String monedaOrigen, String monedaDestino) {
        String token = tokenActivo();
        ContratoWSEureka.DatosConversion c = invocar(() -> puertoConversion.convertir(token, importe, monedaOrigen,
                monedaDestino)).conversion;
        if (c == null) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió la conversión.");
        }
        return new ConversionModelo(c.importe, c.monedaOrigen, c.monedaDestino, c.tasa, c.fechaTasa,
                c.importeConvertido, c.proveedor, Boolean.TRUE.equals(c.desdeCache), c.advertencia);
    }

    public SaldosConvertidosModelo convertirSaldos(String monedaDestino) {
        String token = tokenActivo();
        Respuesta respuesta = invocar(() -> puertoConversion.convertirSaldos(token, monedaDestino));
        List<SaldoConvertidoModelo> saldos = lista(respuesta.saldosConvertidos).stream()
                .map(d -> new SaldoConvertidoModelo(d.cuenta, d.moneda, d.saldo, d.monedaDestino, d.saldoConvertido,
                        d.tasa)).toList();
        return new SaldosConvertidosModelo(monedaDestino, saldos, respuesta.totalConvertido, respuesta.advertencia);
    }

    // ---------------------------------------------------------------- Agencias (RF-11, RF-12)

    public List<AgenciaModelo> listarAgencias() {
        String token = tokenActivo();
        return lista(invocar(() -> puertoAgencia.listarAgencias(token)).agencias).stream()
                .map(ClienteWSEureka::aAgencia).toList();
    }

    public RutaModelo calcularRuta(String codigoAgencia, BigDecimal latitud, BigDecimal longitud) {
        String token = tokenActivo();
        ContratoWSEureka.DatosRuta r = invocar(() -> puertoAgencia.calcularRuta(token, codigoAgencia, latitud,
                longitud)).ruta;
        if (r == null) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió la ruta.");
        }
        List<AlternativaModelo> alternativas = new ArrayList<>();
        for (ContratoWSEureka.DatosAlternativa a : lista(r.alternativas)) {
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
        return lista(invocar(() -> puertoPagoQR.listarEstablecimientos(token)).establecimientos).stream()
                .map(ClienteWSEureka::aEstablecimiento).toList();
    }

    public CodigoQRModelo generarQR(long idEstablecimiento) {
        String token = tokenActivo();
        return aQR(invocar(() -> puertoPagoQR.generarQR(token, idEstablecimiento)).qr);
    }

    /** estado: ACTIVO o INACTIVO. */
    public CodigoQRModelo cambiarEstadoQR(long idQr, String estado) {
        String token = tokenActivo();
        return aQR(invocar(() -> puertoPagoQR.cambiarEstadoQR(token, idQr, estado)).qr);
    }

    /** PNG de 300×300 en base64, tal como lo envía el servidor (la vista lo muestra en un img). */
    public String obtenerImagenQR(long idQr) {
        String token = tokenActivo();
        String imagen = invocar(() -> puertoPagoQR.obtenerImagenQR(token, idQr)).imagenQR;
        if (imagen == null || imagen.isBlank()) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió la imagen del código QR.");
        }
        return imagen;
    }

    // ---------------------------------------------------------------- Pagos con QR (RF-15 a RF-19)

    /** contenido: el texto completo del QR (EUREKABANK|PAY|...) o solo su token. */
    public QRValidadoModelo validarQR(String contenido) {
        String token = tokenActivo();
        Respuesta respuesta = invocar(() -> puertoPagoQR.validarQR(token, contenido));
        if (respuesta.qr == null || respuesta.establecimiento == null) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió el comercio del código QR.");
        }
        return new QRValidadoModelo(aQR(respuesta.qr), aEstablecimiento(respuesta.establecimiento));
    }

    /** claveIdempotencia: la misma en los reintentos de un mismo pago; el servidor no cobra dos veces. */
    public PagoModelo pagarQR(String tokenQR, String cuentaOrigen, BigDecimal importe, String claveIdempotencia) {
        String token = tokenActivo();
        return aPago(invocar(() -> puertoPagoQR.pagarQR(token, tokenQR, cuentaOrigen, importe,
                claveIdempotencia)).pago);
    }

    public PagoModelo consultarComprobante(String referencia) {
        String token = tokenActivo();
        return aPago(invocar(() -> puertoPagoQR.consultarComprobante(token, referencia)).pago);
    }

    /** Pagos del cliente, el más reciente primero. */
    public List<PagoModelo> historialPagos() {
        String token = tokenActivo();
        return lista(invocar(() -> puertoPagoQR.historialPagos(token)).pagos).stream()
                .map(ClienteWSEureka::aPago).toList();
    }

    public CobrosModelo cobrosRecibidos() {
        String token = tokenActivo();
        ContratoWSEureka.DatosResumenCobros c = invocar(() -> puertoPagoQR.cobrosRecibidos(token)).cobros;
        if (c == null) {
            return new CobrosModelo(0, BigDecimal.ZERO, List.of(), List.of());
        }
        return new CobrosModelo(c.cantidad, c.total,
                lista(c.establecimientos).stream().map(ClienteWSEureka::aEstablecimiento).toList(),
                lista(c.pagos).stream().map(ClienteWSEureka::aPago).toList());
    }

    // ---------------------------------------------------------------- Conversión de datos del contrato

    private static CuentaModelo aCuenta(ContratoWSEureka.DatosCuenta d) {
        return new CuentaModelo(d.codigo, d.titular, d.moneda, d.saldo, d.estado, d.sucursal, d.fechaCreacion);
    }

    private static AgenciaModelo aAgencia(ContratoWSEureka.DatosAgencia a) {
        return new AgenciaModelo(a.codigo, a.nombre, a.direccion, a.ciudad, a.telefono, a.correo, a.latitud,
                a.longitud, a.horario, a.servicios);
    }

    private static CodigoQRModelo aQR(ContratoWSEureka.DatosCodigoQR q) {
        if (q == null) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió el código QR.");
        }
        return new CodigoQRModelo(q.id, q.idEstablecimiento, q.token, q.contenido, q.estado, q.fechaCreacion,
                q.fechaExpiracion, q.expirado);
    }

    private static EstablecimientoModelo aEstablecimiento(ContratoWSEureka.DatosEstablecimiento e) {
        return new EstablecimientoModelo(e.id, e.nombre, e.ruc, e.direccion, e.telefono, e.correo,
                e.cuentaReceptora, e.moneda, e.estado, lista(e.codigos).stream().map(ClienteWSEureka::aQR).toList(),
                e.cobros, e.totalCobrado);
    }

    private static PagoModelo aPago(ContratoWSEureka.DatosPago p) {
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

    /**
     * Ejecuta la llamada SOAP y traduce sus errores: un SOAP Fault trae el detalle ErrorServicio
     * (codigo, mensaje); cualquier otra falla es de comunicación con el servidor.
     */
    private Respuesta invocar(Supplier<Respuesta> llamada) {
        Respuesta respuesta;
        try {
            respuesta = llamada.get();
        } catch (SOAPFaultException ex) {
            ErrorServicioModelo error = leerFault(ex);
            if (error.requiereNuevoLogin()) {
                sesion = null;
            }
            throw error;
        } catch (WebServiceException ex) {
            throw new ErrorServicioModelo("No se pudo comunicar con el servidor " + baseUrl
                    + ". Verifique que Payara esté activo.", ex);
        }
        if (respuesta == null || !ESTADO_OK.equals(respuesta.estado)) {
            throw new ErrorServicioModelo(null, "El servidor devolvió una respuesta inesperada.");
        }
        return respuesta;
    }

    private static ErrorServicioModelo leerFault(SOAPFaultException ex) {
        String mensaje = ex.getFault().getFaultString();
        Detail detalle = ex.getFault().getDetail();
        if (detalle != null) {
            Iterator<?> entradas = detalle.getDetailEntries();
            while (entradas.hasNext()) {
                if (entradas.next() instanceof Element entrada && "ErrorServicio".equals(entrada.getLocalName())) {
                    String codigo = textoHijo(entrada, "codigo");
                    String texto = textoHijo(entrada, "mensaje");
                    return new ErrorServicioModelo(codigo, texto != null ? texto : mensaje);
                }
            }
        }
        return new ErrorServicioModelo(null, mensaje);
    }

    private static String textoHijo(Element padre, String nombre) {
        NodeList hijos = padre.getChildNodes();
        for (int i = 0; i < hijos.getLength(); i++) {
            Node hijo = hijos.item(i);
            String local = hijo.getLocalName() != null ? hijo.getLocalName() : hijo.getNodeName();
            if (hijo.getNodeType() == Node.ELEMENT_NODE && nombre.equals(local)) {
                return hijo.getTextContent();
            }
        }
        return null;
    }
}
