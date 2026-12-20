package ec.edu.monster.controladores.recursos;

import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.servicios.ServicioPagoQr;
import ec.edu.monster.vista.RespuestaDto;
import ec.edu.monster.vista.SolicitudPagoQrDto;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import java.util.concurrent.CompletionStage;

/**
 * Pago con código QR de una factura.
 * <pre>
 *   GET  /api/pagos-qr/{token}
 *   GET  /api/pagos-qr/{token}/imagen  image/png
 *   POST /api/pagos-qr/{token}/pagar   {cuentaOrigen, claveIdempotencia}
 *   GET  /api/pagos-qr/{token}/comprobante
 *   POST /api/pagos-qr/{token}/cancelar
 * </pre>
 *
 * @author carlo
 */
@Path("pagos-qr/{token}")
@Protegido
@RequestScoped
public class PagoQrRecurso extends RecursoBase {

    @Inject
    private ServicioPagoQr servicio;

    @GET
    public CompletionStage<RespuestaDto> buscar(@PathParam("token") String token) {
        return aparte(sesion -> RespuestaDto.ok(servicio.cobro(token)));
    }

    /** Sin @Produces: los clientes piden con Accept application/json y la respuesta es una imagen. */
    @GET
    @Path("imagen")
    public CompletionStage<Response> imagen(@PathParam("token") String token) {
        return aparte(sesion -> Response.ok(servicio.imagen(token)).type("image/png").build());
    }

    @POST
    @Path("pagar")
    public CompletionStage<RespuestaDto> pagar(@PathParam("token") String token, SolicitudPagoQrDto s) {
        cuerpo(s);
        return aparte(sesion -> RespuestaDto.ok(servicio.pagar(token, sesion, s), "Pago registrado"));
    }

    @GET
    @Path("comprobante")
    public CompletionStage<RespuestaDto> comprobante(@PathParam("token") String token) {
        return aparte(sesion -> RespuestaDto.ok(servicio.comprobante(token)));
    }

    @POST
    @Path("cancelar")
    public CompletionStage<RespuestaDto> cancelar(@PathParam("token") String token) {
        return aparte(sesion -> RespuestaDto.ok(servicio.cancelar(token, sesion), "Pago cancelado"));
    }
}
