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
import com.google.gson.JsonObject;
import static ec.edu.monster.servicio.ClienteRest.*;

/**
 * Acceso al servicio REST de comercios y pagos con QR (PagoQRWS): RF-13 a RF-19. Comercios y QR
 * son del cajero; validar, pagar, comprobante e historial, del cliente; los cobros, de los dos.
 */
public class PagoQRRestService {


    private final ClienteRest cliente;

    public PagoQRRestService() {
        this(new ClienteRest());
    }

    public PagoQRRestService(ClienteRest cliente) {
        this.cliente = cliente;
    }

    // ---- Cajero (RF-13, RF-14)

    public List<EstablecimientoModelo> listarEstablecimientos(String token) {
        JsonObject respuesta = cliente.solicitar("GET", "/comercios", token, null);
        return MapeoRest.establecimientos(ClienteRest.lista(respuesta, "establecimientos"));
    }

    public CodigoQRModelo generarQR(String token, long idEstablecimiento) {
        JsonObject respuesta = cliente.solicitar("POST", "/comercios/" + idEstablecimiento + "/qr", token, null);
        return MapeoRest.qr(ClienteRest.hijo(respuesta, "qr"));
    }

    /** estado: ACTIVO o INACTIVO. */
    public CodigoQRModelo cambiarEstadoQR(String token, long idQr, String estado) {
        JsonObject respuesta = cliente.solicitar("PUT", "/qr/" + idQr + "/estado", token, json("estado", estado));
        return MapeoRest.qr(ClienteRest.hijo(respuesta, "qr"));
    }

    /** PNG de 300×300 que genera el servidor, ya decodificado de base64. */
    public byte[] obtenerImagenQR(String token, long idQr) {
        JsonObject respuesta = cliente.solicitar("GET", "/qr/" + idQr + "/imagen", token, null);
        String imagen = ClienteRest.texto(respuesta, "imagenQR");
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
        JsonObject respuesta = cliente.solicitar("POST", "/pagos/validar", token, json("contenido", contenido));
        JsonObject qr = ClienteRest.hijo(respuesta, "qr");
        JsonObject establecimiento = ClienteRest.hijo(respuesta, "establecimiento");
        if (qr == null || establecimiento == null) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió el comercio del código QR.");
        }
        return new QRValidadoModelo(MapeoRest.qr(qr), MapeoRest.establecimiento(establecimiento));
    }

    /** claveIdempotencia: la misma en los reintentos de un mismo pago; el servidor no cobra dos veces. */
    public PagoModelo pagarQR(String token, String tokenQR, String cuentaOrigen, BigDecimal importe,
            String claveIdempotencia) {
        JsonObject respuesta = cliente.solicitar("POST", "/pagos", token, json("tokenQR", tokenQR, "cuentaOrigen", cuentaOrigen, "importe", importe, "claveIdempotencia", claveIdempotencia));
        return MapeoRest.pago(ClienteRest.hijo(respuesta, "pago"));
    }

    public PagoModelo consultarComprobante(String token, String referencia) {
        JsonObject respuesta = cliente.solicitar("GET", "/pagos/" + cod(referencia), token, null);
        return MapeoRest.pago(ClienteRest.hijo(respuesta, "pago"));
    }

    /** Pagos del cliente, el más reciente primero. */
    public List<PagoModelo> historialPagos(String token) {
        JsonObject respuesta = cliente.solicitar("GET", "/pagos", token, null);
        return MapeoRest.pagos(ClienteRest.lista(respuesta, "pagos"));
    }

    // ---- Ambos roles (RF-19)

    public CobrosModelo cobrosRecibidos(String token) {
        JsonObject respuesta = cliente.solicitar("GET", "/cobros", token, null);
        JsonObject c = ClienteRest.hijo(respuesta, "cobros");
        if (c == null) {
            return new CobrosModelo(0, BigDecimal.ZERO, Collections.<EstablecimientoModelo>emptyList(),
                    Collections.<PagoModelo>emptyList());
        }
        Integer cantidad = ClienteRest.entero(c, "cantidad");
        return new CobrosModelo(cantidad == null ? 0 : cantidad, ClienteRest.decimal(c, "total"),
                MapeoRest.establecimientos(ClienteRest.lista(c, "establecimientos")),
                MapeoRest.pagos(ClienteRest.lista(c, "pagos")));
    }
}
