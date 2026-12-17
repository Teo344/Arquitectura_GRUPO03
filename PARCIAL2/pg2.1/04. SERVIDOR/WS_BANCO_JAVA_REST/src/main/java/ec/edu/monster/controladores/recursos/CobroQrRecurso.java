package ec.edu.monster.controladores.recursos;

import ec.edu.monster.modelo.CobroQr;
import ec.edu.monster.servicios.ServicioCobroQr;
import ec.edu.monster.vista.CobroQrDto;
import ec.edu.monster.vista.Mapeador;
import ec.edu.monster.vista.RespuestaDto;
import ec.edu.monster.vista.SolicitudCobroDto;
import ec.edu.monster.vista.SolicitudPagoDto;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;

/**
 * Cobros con código QR: crear, consultar, imagen, pagar y anular.
 * <pre>
 *   POST /api/cobros-qr                 {cuentaDestino, importe, concepto, referencia, minutosVigencia}
 *   GET  /api/cobros-qr/{token}
 *   GET  /api/cobros-qr/{token}/imagen  image/png
 *   GET  /api/cobros-qr/{token}/pago    404 QR-001 si todavía no se paga
 *   POST /api/cobros-qr/{token}/pagar   {cuentaOrigen, cedula, claveIdempotencia}
 *   PUT  /api/cobros-qr/{token}/anular
 * </pre>
 *
 * @author carlo
 */
@Path("cobros-qr")
@RequestScoped
public class CobroQrRecurso {

    @Inject
    private ServicioCobroQr servicio;

    @POST
    public RespuestaDto crear(SolicitudCobroDto solicitud) {
        SolicitudCobroDto s = solicitud == null ? new SolicitudCobroDto() : solicitud;
        return RespuestaDto.ok(dto(servicio.crear(s.cuentaDestino, s.importe, s.concepto, s.referencia, s.minutosVigencia)),
                "Cobro QR generado");
    }

    @GET
    @Path("{token}")
    public RespuestaDto consultar(@PathParam("token") String token) {
        return RespuestaDto.ok(dto(servicio.consultar(token)));
    }

    /** Sin @Produces: los clientes piden con Accept application/json y la respuesta es una imagen. */
    @GET
    @Path("{token}/imagen")
    public Response imagen(@PathParam("token") String token) {
        return Response.ok(servicio.imagen(token)).type("image/png").build();
    }

    @GET
    @Path("{token}/pago")
    public RespuestaDto pago(@PathParam("token") String token) {
        return RespuestaDto.ok(Mapeador.pago(servicio.pagoDe(token)));
    }

    @POST
    @Path("{token}/pagar")
    public RespuestaDto pagar(@PathParam("token") String token, SolicitudPagoDto solicitud) {
        SolicitudPagoDto s = solicitud == null ? new SolicitudPagoDto() : solicitud;
        return RespuestaDto.ok(Mapeador.pago(servicio.pagar(token, s.cuentaOrigen, s.cedula, s.claveIdempotencia)), "Pago registrado");
    }

    @PUT
    @Path("{token}/anular")
    public RespuestaDto anular(@PathParam("token") String token) {
        return RespuestaDto.ok(dto(servicio.anular(token)), "Cobro anulado");
    }

    private CobroQrDto dto(CobroQr cobro) {
        return Mapeador.cobro(cobro, servicio.contenido(cobro));
    }
}
