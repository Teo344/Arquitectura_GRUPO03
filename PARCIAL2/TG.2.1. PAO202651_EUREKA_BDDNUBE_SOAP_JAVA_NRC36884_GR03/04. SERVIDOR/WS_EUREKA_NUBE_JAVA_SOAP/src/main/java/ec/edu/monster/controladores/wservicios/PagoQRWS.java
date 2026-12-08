package ec.edu.monster.controladores.wservicios;

import ec.edu.monster.seguridad.ManejadorAutenticacion;
import ec.edu.monster.seguridad.Sesion;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.servicios.ServicioComercio;
import ec.edu.monster.servicios.ServicioPagoQR;
import ec.edu.monster.vista.RespuestaDto;
import ec.edu.monster.vista.RespuestaMapeador;
import jakarta.annotation.Resource;
import jakarta.inject.Inject;
import jakarta.jws.HandlerChain;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import jakarta.xml.ws.WebServiceContext;
import java.math.BigDecimal;

/**
 * Comercios, códigos QR y pagos con QR (RF-13 a RF-19).
 * <ul>
 *   <li>CAJERO: listarEstablecimientos, generarQR, cambiarEstadoQR, obtenerImagenQR (PNG base64).</li>
 *   <li>CLIENTE: validarQR, pagarQR (ACID e idempotente), consultarComprobante, historialPagos.</li>
 *   <li>Ambos: cobrosRecibidos (el cajero ve todos los comercios; el cliente, los suyos).</li>
 * </ul>
 * El contenido de un QR es EUREKABANK|PAY|&lt;uuid&gt;; validarQR y pagarQR aceptan el texto completo o
 * solo el UUID. claveIdempotencia: UUID que genera el cliente al abrir la confirmación y reutiliza
 * en los reintentos; un segundo pago con la misma clave devuelve el mismo comprobante.
 *
 * @author carlo
 */
@WebService(serviceName = "PagoQRWS")
@HandlerChain(file = "Eureka_handler.xml")
public class PagoQRWS {

    @Resource
    private WebServiceContext contexto;

    @Inject
    private ServicioComercio servicioComercio;

    @Inject
    private ServicioPagoQR servicioPagoQR;

    @Inject
    private RespuestaMapeador mapeador;

    @WebMethod(operationName = "listarEstablecimientos")
    public RespuestaDto listarEstablecimientos(
            @WebParam(name = "token", header = true) String token) throws ExcepcionServicio {
        return mapeador.deEstablecimientos(servicioComercio.listarEstablecimientos(sesion()));
    }

    @WebMethod(operationName = "generarQR")
    public RespuestaDto generarQR(
            @WebParam(name = "token", header = true) String token,
            @WebParam(name = "idEstablecimiento") Long idEstablecimiento) throws ExcepcionServicio {
        return mapeador.deQR(servicioComercio.generarQR(sesion(), idEstablecimiento), "Código QR generado");
    }

    /** estado: ACTIVO o INACTIVO. */
    @WebMethod(operationName = "cambiarEstadoQR")
    public RespuestaDto cambiarEstadoQR(
            @WebParam(name = "token", header = true) String token,
            @WebParam(name = "idQr") Long idQr,
            @WebParam(name = "estado") String estado) throws ExcepcionServicio {
        return mapeador.deQR(servicioComercio.cambiarEstadoQR(sesion(), idQr, estado), "Estado del código QR actualizado");
    }

    @WebMethod(operationName = "obtenerImagenQR")
    public RespuestaDto obtenerImagenQR(
            @WebParam(name = "token", header = true) String token,
            @WebParam(name = "idQr") Long idQr) throws ExcepcionServicio {
        return mapeador.deImagenQR(servicioComercio.obtenerImagenQR(sesion(), idQr));
    }

    @WebMethod(operationName = "validarQR")
    public RespuestaDto validarQR(
            @WebParam(name = "token", header = true) String token,
            @WebParam(name = "contenido") String contenido) throws ExcepcionServicio {
        return mapeador.deQRValidado(servicioPagoQR.validarQR(sesion(), contenido));
    }

    /**
     * El parámetro del QR se llama "tokenQR" en el XML para no chocar con la cabecera "token" de la
     * sesión; acepta el contenido completo del QR o solo su UUID.
     */
    @WebMethod(operationName = "pagarQR")
    public RespuestaDto pagarQR(
            @WebParam(name = "token", header = true) String token,
            @WebParam(name = "tokenQR") String tokenQR,
            @WebParam(name = "cuentaOrigen") String cuentaOrigen,
            @WebParam(name = "importe") BigDecimal importe,
            @WebParam(name = "claveIdempotencia") String claveIdempotencia) throws ExcepcionServicio {
        return mapeador.dePago(servicioPagoQR.pagarQR(sesion(), tokenQR, cuentaOrigen, importe, claveIdempotencia),
                "Pago realizado");
    }

    @WebMethod(operationName = "consultarComprobante")
    public RespuestaDto consultarComprobante(
            @WebParam(name = "token", header = true) String token,
            @WebParam(name = "referencia") String referencia) throws ExcepcionServicio {
        return mapeador.dePago(servicioPagoQR.consultarComprobante(sesion(), referencia), "Comprobante de pago");
    }

    @WebMethod(operationName = "historialPagos")
    public RespuestaDto historialPagos(
            @WebParam(name = "token", header = true) String token) throws ExcepcionServicio {
        return mapeador.deHistorial(servicioPagoQR.historialPagos(sesion()));
    }

    @WebMethod(operationName = "cobrosRecibidos")
    public RespuestaDto cobrosRecibidos(
            @WebParam(name = "token", header = true) String token) throws ExcepcionServicio {
        return mapeador.deCobros(servicioPagoQR.cobrosRecibidos(sesion()));
    }

    private Sesion sesion() {
        return (Sesion) contexto.getMessageContext().get(ManejadorAutenticacion.PROPIEDAD_SESION);
    }
}
