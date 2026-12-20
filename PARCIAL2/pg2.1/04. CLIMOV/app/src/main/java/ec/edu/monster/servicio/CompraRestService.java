package ec.edu.monster.servicio;

import ec.edu.monster.modelo.AsistenteModelo;
import ec.edu.monster.modelo.CobroQRModelo;
import ec.edu.monster.modelo.CotizacionModelo;
import ec.edu.monster.modelo.CreditoModelo;
import ec.edu.monster.modelo.CuentaBancoModelo;
import ec.edu.monster.modelo.ErrorServicioModelo;
import ec.edu.monster.modelo.FacturaModelo;
import ec.edu.monster.modelo.ItemCarritoModelo;
import ec.edu.monster.modelo.PagoQRModelo;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Recursos del cliente: /carrito, /facturas, /creditos, /cuentas-bancarias y /pagos-qr.
 *
 * @author Antonio Revilla
 */
public class CompraRestService implements ContratoRest {

    private static final String QR = "QR";
    private static final String PAGADA = "PAGADA";
    /** El token del cobro es lo último del contenido del QR: http://.../PagoQR/{token} */
    private static final Pattern TOKEN_QR = Pattern.compile(
            "(?:^|[/|=])([0-9A-Za-z_-]{20,64})/?$");

    private final ClienteRest cliente;

    public CompraRestService() {
        this(new ClienteRest());
    }

    public CompraRestService(ClienteRest cliente) {
        this.cliente = cliente;
    }

    public void reservarAsiento(String token, String codigoAsiento) {
        cliente.solicitar("POST", "/carrito/asientos/" + ClienteRest.cod(codigoAsiento), token, null);
    }

    public void liberarAsiento(String token, String codigoAsiento) {
        cliente.solicitar("DELETE", "/carrito/asientos/" + ClienteRest.cod(codigoAsiento), token, null);
    }

    public void vaciarCarrito(String token) {
        cliente.solicitar("DELETE", "/carrito", token, null);
    }

    public List<ItemCarritoModelo> verCarrito(String token) {
        return MapeoRest.convertir(ClienteRest.leer(cliente.consultar(token, "/carrito"), DatosCarrito.class).items, MapeoRest::aItem);
    }

    /**
     * Totales de la compra sin registrarla.
     *
     * @param formaPago EFECTIVO, CREDITO o QR
     * @param numCuotas solo con CREDITO, de 3 a 18
     * @param cedulaCliente solo el administrador, cuando vende a un cliente; vacía: compra para sí
     * @param moneda vacía o USD: sin conversión
     */
    public CotizacionModelo cotizarCompra(String token, String formaPago, Integer numCuotas, String cedulaCliente, String moneda) {
        DatosSimulacion s = ClienteRest.leer(cliente.solicitar("POST", "/facturas/simulacion", token, ClienteRest.json("formaPago", formaPago,
                "plazoMeses", numCuotas, "clienteCedula", ClienteRest.vacioANulo(cedulaCliente), "moneda", ClienteRest.monedaONulo(moneda))),
                DatosSimulacion.class);
        DatosEvaluacion e = s.credito;
        return new CotizacionModelo(MapeoRest.convertir(s.items, MapeoRest::aItem), s.clienteCedula, s.cliente,
                s.formaPago, s.totales.subtotal, s.totales.descuento, s.totales.iva, s.totales.total, s.plazoMeses,
                e == null ? null : e.sujetoCredito, e != null && e.alcanza,
                e == null || e.motivos == null ? "" : String.join("; ", e.motivos), e == null ? null : e.montoMaximo,
                e == null || e.simulacion == null ? List.of()
                        : MapeoRest.convertir(e.simulacion.cuotas, MapeoRest::aCuota),
                MapeoRest.aConversion(s.totales.total, s.conversion));
    }

    /**
     * Funcionalidad 3: factura los asientos del carrito. Con QR la factura queda PENDIENTE_QR hasta que se
     * pague su código (pagarQR).
     *
     * @param asistentes código del asiento → quién se sentará en él
     */
    public FacturaModelo comprar(String token, String formaPago, Integer numCuotas, Map<String, AsistenteModelo> asistentes,
            String cedulaCliente) {
        List<Map<String, String>> ocupantes = new ArrayList<>();
        asistentes.forEach((asiento, a) -> {
            Map<String, String> ocupante = new LinkedHashMap<>();
            ocupante.put("asiento", asiento);
            ocupante.put("nombre", a.getNombre());
            ocupante.put("cedula", a.getCedula());
            ocupantes.add(ocupante);
        });
        return MapeoRest.aFactura(ClienteRest.leer(cliente.solicitar("POST", "/facturas", token, ClienteRest.json("formaPago", formaPago,
                "plazoMeses", numCuotas, "clienteCedula", ClienteRest.vacioANulo(cedulaCliente), "ocupantes", ocupantes)),
                DatosFactura.class), null);
    }

    public List<FacturaModelo> misCompras(String token, String cedula) {
        return MapeoRest.convertir(ClienteRest.lista(cliente.consultar(token, "/facturas?cedula="
                + ClienteRest.cod(cedula)), DatosFactura[].class), f -> MapeoRest.aFactura(f, null));
    }

    /**
     * Factura con sus boletos; a crédito, con la tabla de amortización del banco, y pagada con QR, con su
     * comprobante. moneda: en cuál se quiere ver también el total (vacía o USD: sin conversión).
     */
    public FacturaModelo consultarFactura(String token, String numeroFactura, String moneda) {
        String m = ClienteRest.monedaONulo(moneda);
        DatosFactura f = ClienteRest.leer(cliente.consultar(token, "/facturas/" + ClienteRest.cod(numeroFactura) + (m == null ? "" : "?moneda=" + ClienteRest.cod(m))),
                DatosFactura.class);
        PagoQRModelo pago = null;
        if (QR.equals(f.formaPago) && PAGADA.equals(f.estado) && f.qr != null) {
            try {
                pago = consultarComprobanteQR(token, f.qr.token);
            } catch (ErrorServicioModelo ex) {
                if (ex.requiereNuevoLogin()) {
                    throw ex;
                }
                // Sin el banco la factura se muestra igual, sin el comprobante
            }
        }
        return MapeoRest.aFactura(f, pago);
    }

    /** Mis créditos directos, con las cuotas pagadas y el saldo pendiente. */
    public List<CreditoModelo> listarCreditos(String token) {
        return MapeoRest.convertir(ClienteRest.lista(cliente.consultar(token, "/creditos"), DatosCredito[].class), MapeoRest::aCredito);
    }

    public CreditoModelo consultarCredito(String token, int codigo) {
        return MapeoRest.aCredito(ClienteRest.leer(cliente.consultar(token, "/creditos/" + codigo), DatosCredito.class));
    }

    /** Paga la siguiente cuota desde una cuenta propia; el banco las cobra en orden. */
    public CreditoModelo pagarCuota(String token, int codigoCredito, int numeroCuota, String cuentaOrigen) {
        return MapeoRest.aCredito(ClienteRest.leer(cliente.solicitar("POST", "/creditos/" + codigoCredito + "/cuotas/" + numeroCuota + "/pagar",
                token, ClienteRest.json("cuentaOrigen", cuentaOrigen)), DatosCredito.class));
    }

    /** Mis cuentas en el banco, para elegir desde cuál pagar. */
    public List<CuentaBancoModelo> listarCuentasBanco(String token) {
        return MapeoRest.convertir(ClienteRest.lista(cliente.consultar(token, "/cuentas-bancarias"), DatosCuenta[].class),
                c -> new CuentaBancoModelo(c.numero, c.tipo, c.saldo));
    }

    /** El token que lleva el contenido de un QR de TicketPremium (o el token escrito solo); null si no es uno. */
    public static String tokenDeQR(String contenido) {
        Matcher m = TOKEN_QR.matcher(contenido == null ? "" : contenido.trim());
        return m.find() ? m.group(1) : null;
    }

    /** El cobro de una factura: a quién se paga, cuánto y hasta cuándo. Lo puede ver quien tenga el código. */
    public CobroQRModelo consultarCobroQR(String token, String tokenQR) {
        DatosCobroQR c = ClienteRest.leer(cliente.consultar(token, "/pagos-qr/" + ClienteRest.cod(tokenQR)), DatosCobroQR.class);
        return new CobroQRModelo(c.token, c.factura, c.estadoFactura, c.cliente, c.beneficiario, c.importe, c.concepto,
                c.estado, c.fechaVencimiento, c.contenidoQr);
    }

    /** PNG del código. */
    public byte[] imagenQR(String token, String tokenQR) {
        return cliente.enviar("GET", "/pagos-qr/" + ClienteRest.cod(tokenQR) + "/imagen", token, null);
    }

    /** claveIdempotencia: un UUID nuevo por cada intento de pago; repetirla no cobra dos veces. */
    public PagoQRModelo pagarQR(String token, String tokenQR, String cuentaOrigen, String claveIdempotencia) {
        return MapeoRest.aPagoQR(ClienteRest.leer(cliente.solicitar("POST", "/pagos-qr/" + ClienteRest.cod(tokenQR) + "/pagar", token,
                ClienteRest.json("cuentaOrigen", cuentaOrigen, "claveIdempotencia", claveIdempotencia)), DatosPagoQR.class));
    }

    /** Desiste de una factura pendiente: se anula y sus asientos quedan libres. */
    public void cancelarQR(String token, String tokenQR) {
        cliente.solicitar("POST", "/pagos-qr/" + ClienteRest.cod(tokenQR) + "/cancelar", token, null);
    }

    public PagoQRModelo consultarComprobanteQR(String token, String tokenQR) {
        return MapeoRest.aPagoQR(ClienteRest.leer(cliente.consultar(token, "/pagos-qr/" + ClienteRest.cod(tokenQR) + "/comprobante"), DatosPagoQR.class));
    }

    public List<PagoQRModelo> misPagosQR(String token, String cedula) {
        return MapeoRest.pagosQR(misCompras(token, cedula));
    }
}
