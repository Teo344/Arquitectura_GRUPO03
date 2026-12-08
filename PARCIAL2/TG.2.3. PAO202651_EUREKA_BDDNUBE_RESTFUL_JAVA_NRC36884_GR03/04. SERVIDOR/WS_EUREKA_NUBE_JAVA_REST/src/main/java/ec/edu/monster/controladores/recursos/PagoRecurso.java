package ec.edu.monster.controladores.recursos;

import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.servicios.ServicioPagoQR;
import ec.edu.monster.vista.RespuestaDto;
import ec.edu.monster.vista.RespuestaMapeador;
import ec.edu.monster.vista.SolicitudPagoQRDto;
import ec.edu.monster.vista.SolicitudValidarQRDto;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

/**
 * Pagos con QR del CLIENTE (RF-15 a RF-18): POST /pagos/validar, POST /pagos (ACID e idempotente),
 * GET /pagos/{referencia} y GET /pagos. Los cobros (RF-19) están en ComercioRecurso.
 * El contenido de un QR es EUREKABANK|PAY|&lt;uuid&gt;; validar y pagar aceptan el texto completo o
 * solo el UUID. claveIdempotencia: UUID que genera el cliente al abrir la confirmación y reutiliza
 * en los reintentos; un segundo POST con la misma clave devuelve el mismo comprobante.
 *
 * @author carlo
 */
@Path("pagos")
@Protegido
@Produces(MediaType.APPLICATION_JSON)
public class PagoRecurso {

    @Inject
    private ServicioPagoQR servicioPagoQR;

    @Inject
    private RespuestaMapeador mapeador;

    @Context
    private HttpServletRequest peticion;

    /** Cuerpo {"contenido": "EUREKABANK|PAY|..."}. */
    @POST
    @Path("validar")
    @Consumes(MediaType.APPLICATION_JSON)
    public RespuestaDto validarQR(SolicitudValidarQRDto solicitud) throws ExcepcionServicio {
        String contenido = solicitud != null ? solicitud.contenido : null;
        return mapeador.deQRValidado(servicioPagoQR.validarQR(Parametros.sesion(peticion), contenido));
    }

    /** Cuerpo {tokenQR, cuentaOrigen, importe, claveIdempotencia}. */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public RespuestaDto pagarQR(SolicitudPagoQRDto solicitud) throws ExcepcionServicio {
        SolicitudPagoQRDto s = solicitud != null ? solicitud : new SolicitudPagoQRDto();
        return mapeador.dePago(servicioPagoQR.pagarQR(Parametros.sesion(peticion), s.tokenQR, s.cuentaOrigen,
                s.importe, s.claveIdempotencia), "Pago realizado");
    }

    @GET
    @Path("{referencia}")
    public RespuestaDto consultarComprobante(@PathParam("referencia") String referencia) throws ExcepcionServicio {
        return mapeador.dePago(servicioPagoQR.consultarComprobante(Parametros.sesion(peticion), referencia),
                "Comprobante de pago");
    }

    @GET
    public RespuestaDto historialPagos() throws ExcepcionServicio {
        return mapeador.deHistorial(servicioPagoQR.historialPagos(Parametros.sesion(peticion)));
    }

}
