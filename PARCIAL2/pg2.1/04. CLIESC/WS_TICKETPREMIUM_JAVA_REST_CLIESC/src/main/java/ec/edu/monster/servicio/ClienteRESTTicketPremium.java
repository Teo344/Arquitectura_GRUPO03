package ec.edu.monster.servicio;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import ec.edu.monster.modelo.AlternativaRutaModelo;
import ec.edu.monster.modelo.AsientoModelo;
import ec.edu.monster.modelo.AsistenteModelo;
import ec.edu.monster.modelo.ClienteModelo;
import ec.edu.monster.modelo.CobroQRModelo;
import ec.edu.monster.modelo.CobrosQRModelo;
import ec.edu.monster.modelo.ConversionModelo;
import ec.edu.monster.modelo.CotizacionModelo;
import ec.edu.monster.modelo.CreditoModelo;
import ec.edu.monster.modelo.CuentaBancoModelo;
import ec.edu.monster.modelo.CuotaModelo;
import ec.edu.monster.modelo.DetalleFacturaModelo;
import ec.edu.monster.modelo.ErrorServicioModelo;
import ec.edu.monster.modelo.EstadioModelo;
import ec.edu.monster.modelo.FacturaModelo;
import ec.edu.monster.modelo.ItemCarritoModelo;
import ec.edu.monster.modelo.LocalidadModelo;
import ec.edu.monster.modelo.MonedaModelo;
import ec.edu.monster.modelo.PagoQRModelo;
import ec.edu.monster.modelo.PaisModelo;
import ec.edu.monster.modelo.PartidoModelo;
import ec.edu.monster.modelo.PasoRutaModelo;
import ec.edu.monster.modelo.PlanoModelo;
import ec.edu.monster.modelo.ReporteModelo;
import ec.edu.monster.modelo.ResumenVentaModelo;
import ec.edu.monster.modelo.RutaModelo;
import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.ContratoRESTTicketPremium.*;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Única capa que conoce HTTP y JSON: llama a los recursos RESTful de WS_TICKETPREMIUM_JAVA_REST
 * (/api), guarda la sesión activa (su token viaja como Authorization: Bearer) y convierte las
 * respuestas y los errores en objetos del modelo. Nunca se conecta a la base de datos ni a la FIFA
 * o al banco. En la web hay una instancia por sesión del navegador (HttpSession).
 *
 * @author Antonio Revilla
 */
public class ClienteRESTTicketPremium {

    private static final String ARCHIVO_CONFIGURACION = "/servidor.properties";
    private static final String PROPIEDAD_URL = "servidor.url";
    private static final String ESTADO_OK = "OK";
    private static final String SESION_INVALIDA = "AUTH-003";
    private static final String MONEDA_BASE = "USD";
    private static final String QR = "QR";
    private static final String PAGADA = "PAGADA";

    private static final int TIEMPO_CONEXION_SEG = 8;
    // Comprar llama a la FIFA y al banco desde el servidor: se da margen
    private static final int TIEMPO_RESPUESTA_SEG = 60;

    private static final Gson GSON = new Gson();
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(TIEMPO_CONEXION_SEG)).build();

    /** L-012-3: el último número de la localidad es su lugar alrededor de la cancha. */
    private static final Pattern LOCALIDAD = Pattern.compile("L-[0-9]+-([1-5])");
    private static final List<String> UBICACIONES = List.of("PALCO_NORTE", "PALCO_SUR", "TRIBUNA", "GENERAL_NORTE",
            "GENERAL_SUR");
    /** El token del cobro es lo último del contenido del QR: http://.../PagoQR/{token} */
    private static final Pattern TOKEN_QR = Pattern.compile(
            "(?:^|[/|=])([0-9A-Za-z_-]{20,64})/?$");

    private final String baseUrl;

    private SesionModelo sesion;
    private String ultimoMensaje;

    public ClienteRESTTicketPremium() {
        this.baseUrl = obtenerBaseConfigurada();
    }

    // -Dservidor.url tiene prioridad sobre servidor.properties
    private static String obtenerBaseConfigurada() {
        String base = System.getProperty(PROPIEDAD_URL);
        if (base == null || base.isBlank()) {
            Properties propiedades = new Properties();
            try (InputStream entrada = ClienteRESTTicketPremium.class.getResourceAsStream(ARCHIVO_CONFIGURACION)) {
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

    /** Mensaje del servidor de la última operación correcta (por ejemplo, "Asiento reservado"). */
    public String getUltimoMensaje() {
        return ultimoMensaje;
    }

    // ---------------------------------------------------------------- Autenticación (Bienvenida)

    /** usuario: cédula o correo. */
    public SesionModelo iniciarSesion(String usuario, String clave) {
        sesion = null;
        return guardarSesion(solicitar("POST", "/autenticacion/login", null, json("usuario", usuario, "clave", clave)));
    }

    /**
     * Crea una cuenta de cliente e inicia su sesión. fechaNacimiento: AAAA-MM-DD; genero: MASCULINO,
     * FEMENINO u OTRO.
     */
    public SesionModelo registrarCliente(String cedula, String nombre, String apellido, String fechaNacimiento,
            String genero, String telefono, String email, String clave) {
        sesion = null;
        return guardarSesion(solicitar("POST", "/autenticacion/registro", null, json("cedula", cedula, "nombre", nombre,
                "apellido", apellido, "fechaNacimiento", fechaNacimiento, "genero", genero,
                "telefono", vacioANulo(telefono), "email", email, "clave", clave)));
    }

    private SesionModelo guardarSesion(Respuesta respuesta) {
        DatosSesion datos = leer(respuesta, DatosSesion.class);
        if (datos.token == null || datos.token.isBlank()) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió el token de sesión.");
        }
        try {
            // El servidor envía la expiración en UTC
            sesion = new SesionModelo(datos.token, LocalDateTime.parse(datos.expiraEn).toInstant(ZoneOffset.UTC),
                    datos.cedula, datos.nombre, datos.email, datos.rol);
        } catch (DateTimeParseException | NullPointerException ex) {
            throw new ErrorServicioModelo("El servidor devolvió una expiración de sesión inválida.", ex);
        }
        return sesion;
    }

    /** Invalida el token en el servidor. La sesión local se elimina siempre. */
    public void cerrarSesion() {
        if (sesion == null) {
            return;
        }
        String token = sesion.getToken();
        sesion = null;
        try {
            solicitar("POST", "/autenticacion/logout", token, null);
        } catch (ErrorServicioModelo ex) {
            if (!ex.requiereNuevoLogin()) {
                throw ex;
            }
        }
    }

    // ---------------------------------------------------------------- Partidos (FIFA por medio del servidor)

    /** Funcionalidad 1: partidos disponibles (fecha mayor o igual que hoy). */
    public List<PartidoModelo> listarPartidos() {
        return convertir(lista(consultar("/catalogo/partidos"), DatosPartido[].class),
                ClienteRESTTicketPremium::aPartido);
    }

    /** Funcionalidad 2: localidades con boletos y su precio oficial. */
    public List<LocalidadModelo> listarLocalidades(String codigoPartido) {
        DatosPartido partido = leer(consultar("/catalogo/partidos/" + cod(codigoPartido)), DatosMapa.class).partido;
        Map<String, String> ubicaciones = ubicaciones(partido.localidades);
        return convertir(partido.localidades, l -> new LocalidadModelo(l.codigo, partido.estadioCodigo, partido.codigo,
                ubicaciones.get(l.codigo), l.descripcion, l.asientos, l.disponibilidad, l.precio));
    }

    /** Plano del estadio: marca los asientos de mi carrito y, al administrador, quién compró cada uno. */
    public PlanoModelo consultarPlano(String codigoPartido) {
        DatosMapa mapa = leer(consultar("/catalogo/partidos/" + cod(codigoPartido) + "/asientos"), DatosMapa.class);
        Map<String, String> ubicaciones = ubicaciones(mapa.localidades);
        List<AsientoModelo> asientos = new ArrayList<>();
        if (mapa.localidades != null) {
            for (DatosLocalidadVenta l : mapa.localidades) {
                asientos.addAll(convertir(l.mapa, a -> new AsientoModelo(a.codigo, mapa.partido.codigo, l.codigo,
                        ubicaciones.get(l.codigo), l.descripcion, a.fila, a.numero, a.estado,
                        Boolean.TRUE.equals(a.mio), a.factura, a.clienteCedula, a.cliente, a.ocupanteNombre,
                        a.ocupanteCedula)));
            }
        }
        return new PlanoModelo(aPartido(mapa.partido), asientos);
    }

    /** Lugar de cada localidad en el plano; la que no sigue el código L-999-9 va debajo, con su propio código. */
    private static Map<String, String> ubicaciones(List<DatosLocalidadVenta> localidades) {
        Map<String, String> ubicaciones = new HashMap<>();
        Set<String> usadas = new HashSet<>();
        if (localidades != null) {
            for (DatosLocalidadVenta l : localidades) {
                Matcher m = LOCALIDAD.matcher(l.codigo);
                String ubicacion = m.matches() ? UBICACIONES.get(Integer.parseInt(m.group(1)) - 1) : l.codigo;
                ubicaciones.put(l.codigo, usadas.add(ubicacion) ? ubicacion : l.codigo);
            }
        }
        return ubicaciones;
    }

    // ---------------------------------------------------------------- Compra (carrito, pago y mis compras)

    public void reservarAsiento(String codigoAsiento) {
        solicitar("POST", "/carrito/asientos/" + cod(codigoAsiento), tokenActivo(), null);
    }

    public void liberarAsiento(String codigoAsiento) {
        solicitar("DELETE", "/carrito/asientos/" + cod(codigoAsiento), tokenActivo(), null);
    }

    public void vaciarCarrito() {
        solicitar("DELETE", "/carrito", tokenActivo(), null);
    }

    public List<ItemCarritoModelo> verCarrito() {
        return convertir(leer(consultar("/carrito"), DatosCarrito.class).items, ClienteRESTTicketPremium::aItem);
    }

    /**
     * Totales de la compra sin registrarla.
     *
     * @param formaPago EFECTIVO, CREDITO o QR
     * @param numCuotas solo con CREDITO, de 3 a 18
     * @param cedulaCliente solo el administrador, cuando vende a un cliente; vacía: compra para sí
     * @param moneda vacía o USD: sin conversión
     */
    public CotizacionModelo cotizarCompra(String formaPago, Integer numCuotas, String cedulaCliente, String moneda) {
        DatosSimulacion s = leer(solicitar("POST", "/facturas/simulacion", tokenActivo(), json("formaPago", formaPago,
                "plazoMeses", numCuotas, "clienteCedula", vacioANulo(cedulaCliente), "moneda", monedaONulo(moneda))),
                DatosSimulacion.class);
        DatosEvaluacion e = s.credito;
        return new CotizacionModelo(convertir(s.items, ClienteRESTTicketPremium::aItem), s.clienteCedula, s.cliente,
                s.formaPago, s.totales.subtotal, s.totales.descuento, s.totales.iva, s.totales.total, s.plazoMeses,
                e == null ? null : e.sujetoCredito, e != null && e.alcanza,
                e == null || e.motivos == null ? "" : String.join("; ", e.motivos), e == null ? null : e.montoMaximo,
                e == null || e.simulacion == null ? List.of()
                        : convertir(e.simulacion.cuotas, ClienteRESTTicketPremium::aCuota),
                aConversion(s.totales.total, s.conversion));
    }

    /**
     * Funcionalidad 3: factura los asientos del carrito. Con QR la factura queda PENDIENTE_QR hasta que se
     * pague su código (pagarQR).
     *
     * @param asistentes código del asiento → quién se sentará en él
     */
    public FacturaModelo comprar(String formaPago, Integer numCuotas, Map<String, AsistenteModelo> asistentes,
            String cedulaCliente) {
        List<Map<String, String>> ocupantes = new ArrayList<>();
        asistentes.forEach((asiento, a) -> {
            Map<String, String> ocupante = new LinkedHashMap<>();
            ocupante.put("asiento", asiento);
            ocupante.put("nombre", a.getNombre());
            ocupante.put("cedula", a.getCedula());
            ocupantes.add(ocupante);
        });
        return aFactura(leer(solicitar("POST", "/facturas", tokenActivo(), json("formaPago", formaPago,
                "plazoMeses", numCuotas, "clienteCedula", vacioANulo(cedulaCliente), "ocupantes", ocupantes)),
                DatosFactura.class), null);
    }

    public List<FacturaModelo> misCompras() {
        tokenActivo();
        return facturas("?cedula=" + cod(sesion.getCedula()));
    }

    private List<FacturaModelo> facturas(String filtro) {
        return convertir(lista(consultar("/facturas" + filtro), DatosFactura[].class), f -> aFactura(f, null));
    }

    /**
     * Factura con sus boletos; a crédito, con la tabla de amortización del banco, y pagada con QR, con su
     * comprobante. moneda: en cuál se quiere ver también el total (vacía o USD: sin conversión).
     */
    public FacturaModelo consultarFactura(String numeroFactura, String moneda) {
        String m = monedaONulo(moneda);
        DatosFactura f = leer(consultar("/facturas/" + cod(numeroFactura) + (m == null ? "" : "?moneda=" + cod(m))),
                DatosFactura.class);
        PagoQRModelo pago = null;
        if (QR.equals(f.formaPago) && PAGADA.equals(f.estado) && f.qr != null) {
            try {
                pago = consultarComprobanteQR(f.qr.token);
            } catch (ErrorServicioModelo ex) {
                if (ex.requiereNuevoLogin()) {
                    throw ex;
                }
                // Sin el banco la factura se muestra igual, sin el comprobante
            }
        }
        return aFactura(f, pago);
    }

    // ---------------------------------------------------------------- Créditos del banco

    /** Mis créditos directos, con las cuotas pagadas y el saldo pendiente. */
    public List<CreditoModelo> listarCreditos() {
        return convertir(lista(consultar("/creditos"), DatosCredito[].class), ClienteRESTTicketPremium::aCredito);
    }

    public CreditoModelo consultarCredito(int codigo) {
        return aCredito(leer(consultar("/creditos/" + codigo), DatosCredito.class));
    }

    /** Paga la siguiente cuota desde una cuenta propia; el banco las cobra en orden. */
    public CreditoModelo pagarCuota(int codigoCredito, int numeroCuota, String cuentaOrigen) {
        return aCredito(leer(solicitar("POST", "/creditos/" + codigoCredito + "/cuotas/" + numeroCuota + "/pagar",
                tokenActivo(), json("cuentaOrigen", cuentaOrigen)), DatosCredito.class));
    }

    /** Mis cuentas en el banco, para elegir desde cuál pagar. */
    public List<CuentaBancoModelo> listarCuentasBanco() {
        return convertir(lista(consultar("/cuentas-bancarias"), DatosCuenta[].class),
                c -> new CuentaBancoModelo(c.numero, c.tipo, c.saldo));
    }

    // ---------------------------------------------------------------- Mashup: pago con código QR

    /** El token que lleva el contenido de un QR de TicketPremium (o el token escrito solo); null si no es uno. */
    public static String tokenDeQR(String contenido) {
        Matcher m = TOKEN_QR.matcher(contenido == null ? "" : contenido.trim());
        return m.find() ? m.group(1) : null;
    }

    /** El cobro de una factura: a quién se paga, cuánto y hasta cuándo. Lo puede ver quien tenga el código. */
    public CobroQRModelo consultarCobroQR(String token) {
        DatosCobroQR c = leer(consultar("/pagos-qr/" + cod(token)), DatosCobroQR.class);
        return new CobroQRModelo(c.token, c.factura, c.estadoFactura, c.cliente, c.beneficiario, c.importe, c.concepto,
                c.estado, c.fechaVencimiento, c.contenidoQr);
    }

    /** PNG del código. */
    public byte[] imagenQR(String token) {
        return enviar("GET", "/pagos-qr/" + cod(token) + "/imagen", tokenActivo(), null);
    }

    /** claveIdempotencia: un UUID nuevo por cada intento de pago; repetirla no cobra dos veces. */
    public PagoQRModelo pagarQR(String token, String cuentaOrigen, String claveIdempotencia) {
        return aPagoQR(leer(solicitar("POST", "/pagos-qr/" + cod(token) + "/pagar", tokenActivo(),
                json("cuentaOrigen", cuentaOrigen, "claveIdempotencia", claveIdempotencia)), DatosPagoQR.class));
    }

    /** Desiste de una factura pendiente: se anula y sus asientos quedan libres. */
    public void cancelarQR(String token) {
        solicitar("POST", "/pagos-qr/" + cod(token) + "/cancelar", tokenActivo(), null);
    }

    public PagoQRModelo consultarComprobanteQR(String token) {
        return aPagoQR(leer(consultar("/pagos-qr/" + cod(token) + "/comprobante"), DatosPagoQR.class));
    }

    public List<PagoQRModelo> misPagosQR() {
        return pagosQR(misCompras());
    }

    /** ADMIN: cobros con QR recibidos (dashboard). */
    public CobrosQRModelo cobrosQR() {
        List<PagoQRModelo> pagos = pagosQR(listarFacturas());
        BigDecimal total = pagos.stream().filter(PagoQRModelo::isCompletado).map(PagoQRModelo::getImporte)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CobrosQRModelo((int) pagos.stream().filter(PagoQRModelo::isCompletado).count(),
                (int) pagos.stream().filter(PagoQRModelo::isPendiente).count(), total, pagos);
    }

    private static List<PagoQRModelo> pagosQR(List<FacturaModelo> facturas) {
        List<PagoQRModelo> pagos = new ArrayList<>();
        for (FacturaModelo f : facturas) {
            if (f.isQr()) {
                pagos.add(new PagoQRModelo(f.getTokenQR(), f.getNumero(), f.getFecha(), f.getCedula(), f.getCliente(),
                        null, f.getTotal(), null, f.getEstado()));
            }
        }
        return pagos;
    }

    // ---------------------------------------------------------------- Administración (solo ADMIN)

    public List<PaisModelo> listarPaises() {
        return convertir(lista(consultar("/paises"), DatosPais[].class),
                p -> new PaisModelo(p.codigo, p.nombre, p.continente));
    }

    public void guardarPais(boolean nuevo, String codigo, String nombre, String continente) {
        guardar("/paises", nuevo, codigo, json("codigo", codigo, "nombre", nombre, "continente", continente));
    }

    public void eliminarPais(String codigo) {
        solicitar("DELETE", "/paises/" + cod(codigo), tokenActivo(), null);
    }

    public List<EstadioModelo> listarEstadios() {
        return convertir(lista(consultar("/estadios"), DatosEstadio[].class), ClienteRESTTicketPremium::aEstadio);
    }

    public void guardarEstadio(boolean nuevo, String codigo, String nombre, String ciudad, Integer capacidad,
            String codPais, BigDecimal latitud, BigDecimal longitud) {
        guardar("/estadios", nuevo, codigo, json("codigo", codigo, "nombre", nombre, "ciudad", ciudad,
                "capacidadTotal", capacidad, "paisCodigo", codPais, "latitud", latitud, "longitud", longitud));
    }

    public void eliminarEstadio(String codigo) {
        solicitar("DELETE", "/estadios/" + cod(codigo), tokenActivo(), null);
    }

    /** codEstadio vacío: todas. */
    public List<LocalidadModelo> listarLocalidadesCatalogo(String codEstadio) {
        String filtro = codEstadio == null || codEstadio.isBlank() ? "" : "?estadio=" + cod(codEstadio);
        return convertir(lista(consultar("/localidades" + filtro), DatosLocalidad[].class),
                l -> new LocalidadModelo(l.codigo, l.estadioCodigo, null, null, l.descripcion, l.capacidad, null,
                        l.precioBase));
    }

    public void guardarLocalidad(boolean nuevo, String codigo, String codEstadio, String descripcion,
            Integer capacidad, BigDecimal precioBase) {
        guardar("/localidades", nuevo, codigo, json("codigo", codigo, "estadioCodigo", codEstadio,
                "descripcion", descripcion, "capacidad", capacidad, "precioBase", precioBase));
    }

    public void eliminarLocalidad(String codigo) {
        solicitar("DELETE", "/localidades/" + cod(codigo), tokenActivo(), null);
    }

    public List<PartidoModelo> listarPartidosCatalogo() {
        return convertir(lista(consultar("/partidos"), DatosPartido[].class), ClienteRESTTicketPremium::aPartido);
    }

    /** fecha: AAAA-MM-DDTHH:MM. */
    public void guardarPartido(boolean nuevo, String codigo, String equipoLocal, String equipoVisita, String fecha,
            String codEstadio) {
        guardar("/partidos", nuevo, codigo, json("codigo", codigo, "equipoLocal", equipoLocal,
                "equipoVisitante", equipoVisita, "fechaHora", fecha, "estadioCodigo", codEstadio));
    }

    public void eliminarPartido(String codigo) {
        solicitar("DELETE", "/partidos/" + cod(codigo), tokenActivo(), null);
    }

    public List<ClienteModelo> listarClientes() {
        return convertir(lista(consultar("/clientes"), DatosCliente[].class), c -> new ClienteModelo(c.cedula, c.nombre,
                c.apellido, c.fechaNacimiento, c.genero, c.telefono, c.email, c.rol, c.estado));
    }

    /** clave: obligatoria al crear; al actualizar, vacía conserva la anterior. */
    public void guardarCliente(boolean nuevo, String cedula, String nombre, String apellido, String fechaNacimiento,
            String genero, String telefono, String email, String rol, String estado, String clave) {
        guardar("/clientes", nuevo, cedula, json("cedula", cedula, "nombre", nombre, "apellido", apellido,
                "fechaNacimiento", fechaNacimiento, "genero", genero, "telefono", vacioANulo(telefono), "email", email,
                "rol", rol, "estado", estado, "clave", vacioANulo(clave)));
    }

    public void eliminarCliente(String cedula) {
        solicitar("DELETE", "/clientes/" + cod(cedula), tokenActivo(), null);
    }

    /** POST crea y PUT /{codigo} actualiza. */
    private void guardar(String recurso, boolean nuevo, String codigo, JsonObject datos) {
        if (nuevo) {
            solicitar("POST", recurso, tokenActivo(), datos);
        } else {
            solicitar("PUT", recurso + "/" + cod(codigo), tokenActivo(), datos);
        }
    }

    /** ADMIN: todas las facturas. */
    public List<FacturaModelo> listarFacturas() {
        return facturas("");
    }

    /** Funcionalidad 4: Resumen de Ventas de un Partido. */
    public ReporteModelo resumenVentas(String codigoPartido) {
        DatosReporte r = leer(consultar("/reportes/ventas/" + cod(codigoPartido)), DatosReporte.class);
        return new ReporteModelo(aPartido(r.partido), convertir(r.localidades, v -> new ResumenVentaModelo(
                v.descripcion, v.asientos, v.vendidos, v.reservados, v.recaudado)), r.totalVendidos, r.totalRecaudado);
    }

    // ---------------------------------------------------------------- Mashup: conversión de moneda

    public List<MonedaModelo> listarMonedas() {
        return convertir(leer(consultar("/conversion/monedas"), DatosMonedas.class).detalle,
                m -> new MonedaModelo(m.codigo, m.nombre, m.simbolo));
    }

    public ConversionModelo convertirMoneda(BigDecimal importe, String monedaOrigen, String monedaDestino) {
        DatosConversion c = leer(consultar("/conversion?importe=" + cod(importe == null ? "" : importe.toPlainString())
                + "&origen=" + cod(monedaOrigen) + "&destino=" + cod(monedaDestino)), DatosConversion.class);
        return new ConversionModelo(c.importe, c.origen, c.destino, c.tasa, c.fecha, c.convertido, c.proveedor, c.aviso);
    }

    // ---------------------------------------------------------------- Mashup: mapa de estadios

    public List<EstadioModelo> listarEstadiosMapa() {
        return convertir(lista(consultar("/mapa-estadios/estadios"), DatosEstadio[].class),
                ClienteRESTTicketPremium::aEstadio);
    }

    /** Mejor ruta en auto desde el punto (latitud, longitud) hasta el estadio. */
    public RutaModelo calcularRutaEstadio(String codigoEstadio, BigDecimal latitud, BigDecimal longitud) {
        DatosRuta r = leer(consultar("/mapa-estadios/ruta?estadio=" + cod(codigoEstadio) + "&lat="
                + cod(latitud.toPlainString()) + "&lon=" + cod(longitud.toPlainString())), DatosRuta.class);
        return new RutaModelo(aEstadio(r.estadio), r.origenLatitud, r.origenLongitud, r.proveedor, r.indiceMasRapida,
                r.indiceMasCorta, convertir(r.alternativas, a -> new AlternativaRutaModelo(a.distanciaMetros,
                        a.duracionSegundos, convertir(a.puntos, p -> new double[]{p.latitud, p.longitud}),
                        convertir(a.pasos, p -> new PasoRutaModelo(p.instruccion, p.distanciaMetros)))));
    }

    // ---------------------------------------------------------------- Conversiones

    private static EstadioModelo aEstadio(DatosEstadio e) {
        DatosPuntoPartida p = e.puntoPartida;
        return new EstadioModelo(e.codigo, e.nombre, e.ciudad, e.capacidadTotal, e.paisCodigo, e.pais, e.latitud,
                e.longitud, p == null ? null : p.nombre, p == null ? null : p.latitud, p == null ? null : p.longitud);
    }

    private static PartidoModelo aPartido(DatosPartido p) {
        return new PartidoModelo(p.codigo, p.equipoLocal, p.equipoVisitante, minutos(p.fechaHora),
                p.ciudad == null ? p.estadio : p.estadio + ", " + p.ciudad, p.estadioCodigo, p.estadio, p.ciudad);
    }

    /** 2027-06-11T18:00:00 → 2027-06-11T18:00, como la escriben los formularios. */
    private static String minutos(String fecha) {
        return fecha != null && fecha.length() > 16 ? fecha.substring(0, 16) : fecha;
    }

    private static ItemCarritoModelo aItem(DatosItem i) {
        AsientoModelo asiento = new AsientoModelo(i.asiento, i.partidoCodigo, null, null, i.localidad, i.fila, i.numero,
                AsientoModelo.RESERVADO, true, null, null, null, null, null);
        return new ItemCarritoModelo(asiento, i.partido, minutos(i.fechaPartido), i.estadio, i.precio, i.venceEn);
    }

    private static CuotaModelo aCuota(DatosCuota c) {
        return new CuotaModelo(c.numero, c.valorCuota, c.interesPagado, c.capitalPagado, c.saldo, c.fechaPago, c.pagada,
                c.fechaCancelacion);
    }

    private static CreditoModelo aCredito(DatosCredito c) {
        return c == null ? null : new CreditoModelo(c.codigo, c.cedula, c.cliente, c.monto, c.plazoMeses, c.tasaAnual,
                c.cuota, c.fechaAprobacion, c.estado, c.referencia, c.totalIntereses, c.totalPagar, c.cuotasPagadas,
                c.saldoPendiente, convertir(c.cuotas, ClienteRESTTicketPremium::aCuota));
    }

    private static PagoQRModelo aPagoQR(DatosPagoQR p) {
        return new PagoQRModelo(p.token, p.factura, p.fecha, null, null, p.cuentaOrigen, p.importe, p.saldoCuentaOrigen,
                p.estadoFactura);
    }

    private static ConversionModelo aConversion(BigDecimal total, DatosTotalConvertido c) {
        return c == null ? null : new ConversionModelo(total, MONEDA_BASE, c.moneda, c.tasa, c.fecha, c.totales.total,
                c.proveedor, c.aviso);
    }

    private static FacturaModelo aFactura(DatosFactura f, PagoQRModelo pago) {
        Integer cuotas = f.plazoMeses != null || f.credito == null ? f.plazoMeses : Integer.valueOf(f.credito.plazoMeses);
        return new FacturaModelo(f.numero, f.fecha, f.clienteCedula, f.cliente, f.formaPago, f.estado, f.subtotal,
                f.descuento, f.iva, f.total, f.vendedorCedula, cuotas,
                convertir(f.detalles, d -> new DetalleFacturaModelo(d.asiento, d.partidoCodigo, d.partido,
                        minutos(d.fechaPartido), d.estadio, d.localidad, d.fila, d.numero, d.precioUnitario,
                        d.ocupanteNombre, d.ocupanteCedula)),
                aCredito(f.credito), f.qr == null ? null : f.qr.token, f.qr == null ? null : f.qr.venceEn, pago,
                aConversion(f.total, f.conversion), f.aviso);
    }

    private static <D, M> List<M> convertir(List<D> datos, Function<D, M> conversion) {
        List<M> modelos = new ArrayList<>();
        if (datos != null) {
            for (D dato : datos) {
                modelos.add(conversion.apply(dato));
            }
        }
        return modelos;
    }

    // ---------------------------------------------------------------- Soporte

    private String tokenActivo() {
        if (sesion == null) {
            throw new ErrorServicioModelo(SESION_INVALIDA, "Debe iniciar sesión");
        }
        return sesion.getToken();
    }

    private Respuesta consultar(String ruta) {
        return solicitar("GET", ruta, tokenActivo(), null);
    }

    /** Envía la petición y lee el sobre JSON; un error del servidor llega como ErrorServicioModelo. */
    private Respuesta solicitar(String metodo, String ruta, String token, JsonObject datos) {
        Respuesta respuesta = leerSobre(enviar(metodo, ruta, token, datos));
        if (respuesta == null || !ESTADO_OK.equals(respuesta.estado)) {
            throw new ErrorServicioModelo(null, "El servidor devolvió una respuesta inesperada.");
        }
        ultimoMensaje = respuesta.mensaje;
        return respuesta;
    }

    private byte[] enviar(String metodo, String ruta, String token, JsonObject datos) {
        HttpRequest.Builder peticion = HttpRequest.newBuilder(URI.create(baseUrl + ruta))
                .timeout(Duration.ofSeconds(TIEMPO_RESPUESTA_SEG));
        if (token != null) {
            peticion.header("Authorization", "Bearer " + token);
        }
        if (datos != null) {
            peticion.header("Content-Type", "application/json; charset=UTF-8");
        }
        peticion.method(metodo, datos == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(datos.toString(), StandardCharsets.UTF_8));
        try {
            HttpResponse<byte[]> respuesta = HTTP.send(peticion.build(), HttpResponse.BodyHandlers.ofByteArray());
            if (respuesta.statusCode() < 200 || respuesta.statusCode() >= 300) {
                throw error(respuesta.statusCode(), leerSobre(respuesta.body()));
            }
            return respuesta.body();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ErrorServicioModelo("La solicitud se interrumpió.", ex);
        } catch (IOException ex) {
            throw new ErrorServicioModelo("No se pudo comunicar con el servidor " + baseUrl
                    + ". Verifique que Payara esté activo.", ex);
        }
    }

    /** El código, el mensaje y los detalles del error; sin el sobre JSON, el servidor no está desplegado. */
    private ErrorServicioModelo error(int estadoHttp, Respuesta respuesta) {
        if (respuesta == null || respuesta.codigo == null) {
            return new ErrorServicioModelo(null, "El servidor " + baseUrl + " respondió HTTP " + estadoHttp
                    + ". Verifique que WS_TICKETPREMIUM_JAVA_REST esté desplegado en Payara.");
        }
        String mensaje = respuesta.mensaje;
        if (respuesta.detalles != null && !respuesta.detalles.isEmpty()) {
            mensaje += ": " + String.join("; ", respuesta.detalles);
        }
        ErrorServicioModelo error = new ErrorServicioModelo(respuesta.codigo, mensaje);
        if (error.requiereNuevoLogin()) {
            sesion = null;
        }
        return error;
    }

    /** null si el cuerpo no es el sobre JSON del servidor. */
    private static Respuesta leerSobre(byte[] cuerpo) {
        try {
            return GSON.fromJson(new String(cuerpo, StandardCharsets.UTF_8), Respuesta.class);
        } catch (JsonParseException ex) {
            return null;
        }
    }

    private static <T> T leer(Respuesta respuesta, Class<T> tipo) {
        JsonElement datos = respuesta.datos;
        if (datos == null || datos.isJsonNull()) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió los datos solicitados.");
        }
        try {
            return GSON.fromJson(datos, tipo);
        } catch (JsonParseException ex) {
            throw new ErrorServicioModelo("El servidor devolvió datos que el cliente no reconoce.", ex);
        }
    }

    private static <T> List<T> lista(Respuesta respuesta, Class<T[]> tipo) {
        return List.of(leer(respuesta, tipo));
    }

    /** Objeto JSON con los pares nombre, valor. */
    private static JsonObject json(Object... pares) {
        JsonObject datos = new JsonObject();
        for (int i = 0; i < pares.length; i += 2) {
            datos.add((String) pares[i], GSON.toJsonTree(pares[i + 1]));
        }
        return datos;
    }

    private static String cod(String valor) {
        return URLEncoder.encode(valor == null ? "" : valor, StandardCharsets.UTF_8).replace("+", "%20");
    }

    private static String vacioANulo(String valor) {
        return valor == null || valor.isBlank() ? null : valor;
    }

    private static String monedaONulo(String moneda) {
        return MONEDA_BASE.equals(moneda) ? null : vacioANulo(moneda);
    }
}
