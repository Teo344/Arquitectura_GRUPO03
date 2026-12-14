package ec.edu.monster.controladores.recursos;

import ec.edu.monster.modelo.CobroQr;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.servicios.ServicioPagoQr;
import ec.edu.monster.vista.PagoQrDto;
import ec.edu.monster.vista.SolicitudCobroQrDto;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

/**
 * Cobros con QR: el comercio los crea y consulta; el pago debita al cliente.
 *
 * @author Mateo Criollo
 */
@Path("cobros-qr")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CobroQrRecurso {

    @Inject
    private ServicioPagoQr servicio;

    @Context
    private UriInfo uriInfo;

    @POST
    public Response crear(SolicitudCobroQrDto solicitud) throws ExcepcionServicio {
        if (solicitud == null) {
            throw new ExcepcionServicio(CodigoError.DATA_001);
        }
        CobroQr cobro = servicio.crear(solicitud.establecimiento, solicitud.referencia, solicitud.monto);
        return Response.created(uriInfo.getAbsolutePathBuilder().path(cobro.token()).build()).entity(cobro).build();
    }

    @GET
    @Path("{token}")
    public CobroQr consultar(@PathParam("token") String token) throws ExcepcionServicio {
        return servicio.consultar(token);
    }

    @POST
    @Path("{token}/pagos")
    public CobroQr pagar(@PathParam("token") String token, PagoQrDto pago) throws ExcepcionServicio {
        if (pago == null) {
            throw new ExcepcionServicio(CodigoError.DATA_001);
        }
        return servicio.pagar(token, pago.cedula, pago.cuenta, pago.claveIdempotencia);
    }
}
