package ec.edu.monster.servicio;

import android.util.Base64;
import ec.edu.monster.modelo.CobrosModelo;
import ec.edu.monster.modelo.CodigoQRModelo;
import ec.edu.monster.modelo.ErrorServicioModelo;
import ec.edu.monster.modelo.EstablecimientoModelo;
import ec.edu.monster.modelo.PagoModelo;
import ec.edu.monster.modelo.QRValidadoModelo;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import org.w3c.dom.Element;

/**
 * Acceso al servicio SOAP de comercios y pagos con QR (PagoQRWS): RF-13 a RF-19. Comercios y QR
 * son del cajero; validar, pagar, comprobante e historial, del cliente; los cobros, de los dos.
 */
public class PagoQRSoapService {

    private static final String SERVICIO = "PagoQRWS";

    private final ClienteSoap cliente;

    public PagoQRSoapService() {
        this(new ClienteSoap());
    }

    public PagoQRSoapService(ClienteSoap cliente) {
        this.cliente = cliente;
    }

    // ---- Cajero (RF-13, RF-14)

    public List<EstablecimientoModelo> listarEstablecimientos(String token) {
        Element respuesta = cliente.invocar(SERVICIO, "listarEstablecimientos", token, null);
        return MapeoSoap.establecimientos(ClienteSoap.lista(respuesta, "establecimientos", "establecimiento"));
    }

    public CodigoQRModelo generarQR(String token, long idEstablecimiento) {
        Element respuesta = cliente.invocar(SERVICIO, "generarQR", token,
                ClienteSoap.elemento("idEstablecimiento", String.valueOf(idEstablecimiento)));
        return MapeoSoap.qr(ClienteSoap.hijo(respuesta, "qr"));
    }

    /** estado: ACTIVO o INACTIVO. */
    public CodigoQRModelo cambiarEstadoQR(String token, long idQr, String estado) {
        Element respuesta = cliente.invocar(SERVICIO, "cambiarEstadoQR", token,
                ClienteSoap.elemento("idQr", String.valueOf(idQr)) + ClienteSoap.elemento("estado", estado));
        return MapeoSoap.qr(ClienteSoap.hijo(respuesta, "qr"));
    }

    /** PNG de 300×300 que genera el servidor, ya decodificado de base64. */
    public byte[] obtenerImagenQR(String token, long idQr) {
        Element respuesta = cliente.invocar(SERVICIO, "obtenerImagenQR", token,
                ClienteSoap.elemento("idQr", String.valueOf(idQr)));
        String imagen = ClienteSoap.texto(respuesta, "imagenQR");
        if (imagen == null || imagen.trim().isEmpty()) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió la imagen del código QR.");
        }
        try {
            return Base64.decode(imagen.trim(), Base64.DEFAULT);
        } catch (IllegalArgumentException ex) {
            throw new ErrorServicioModelo("La imagen del código QR no es válida.", ex);
        }
    }

    // ---- Cliente (RF-15 a RF-18)

    /** contenido: el texto completo del QR (EUREKABANK|PAY|...) o solo su token. */
    public QRValidadoModelo validarQR(String token, String contenido) {
        Element respuesta = cliente.invocar(SERVICIO, "validarQR", token, ClienteSoap.elemento("contenido", contenido));
        Element qr = ClienteSoap.hijo(respuesta, "qr");
        Element establecimiento = ClienteSoap.hijo(respuesta, "establecimiento");
        if (qr == null || establecimiento == null) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió el comercio del código QR.");
        }
        return new QRValidadoModelo(MapeoSoap.qr(qr), MapeoSoap.establecimiento(establecimiento));
    }

    /** claveIdempotencia: la misma en los reintentos de un mismo pago; el servidor no cobra dos veces. */
    public PagoModelo pagarQR(String token, String tokenQR, String cuentaOrigen, BigDecimal importe,
            String claveIdempotencia) {
        Element respuesta = cliente.invocar(SERVICIO, "pagarQR", token,
                ClienteSoap.elemento("tokenQR", tokenQR)
                + ClienteSoap.elemento("cuentaOrigen", cuentaOrigen)
                + ClienteSoap.elemento("importe", importe.toPlainString())
                + ClienteSoap.elemento("claveIdempotencia", claveIdempotencia));
        return MapeoSoap.pago(ClienteSoap.hijo(respuesta, "pago"));
    }

    public PagoModelo consultarComprobante(String token, String referencia) {
        Element respuesta = cliente.invocar(SERVICIO, "consultarComprobante", token,
                ClienteSoap.elemento("referencia", referencia));
        return MapeoSoap.pago(ClienteSoap.hijo(respuesta, "pago"));
    }

    /** Pagos del cliente, el más reciente primero. */
    public List<PagoModelo> historialPagos(String token) {
        Element respuesta = cliente.invocar(SERVICIO, "historialPagos", token, null);
        return MapeoSoap.pagos(ClienteSoap.lista(respuesta, "pagos", "pago"));
    }

    // ---- Ambos roles (RF-19)

    public CobrosModelo cobrosRecibidos(String token) {
        Element respuesta = cliente.invocar(SERVICIO, "cobrosRecibidos", token, null);
        Element c = ClienteSoap.hijo(respuesta, "cobros");
        if (c == null) {
            return new CobrosModelo(0, BigDecimal.ZERO, Collections.<EstablecimientoModelo>emptyList(),
                    Collections.<PagoModelo>emptyList());
        }
        Integer cantidad = ClienteSoap.entero(c, "cantidad");
        return new CobrosModelo(cantidad == null ? 0 : cantidad, ClienteSoap.decimal(c, "total"),
                MapeoSoap.establecimientos(ClienteSoap.lista(c, "establecimientos", "establecimiento")),
                MapeoSoap.pagos(ClienteSoap.lista(c, "pagos", "pago")));
    }
}
