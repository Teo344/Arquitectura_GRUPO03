package ec.edu.monster.controladores.recursos;

import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Credito;
import ec.edu.monster.modelo.Cuota;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.servicios.ServicioCredito;
import ec.edu.monster.vista.SolicitudCreditoDto;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.math.BigDecimal;
import java.util.List;

/**
 * Créditos: simulación, otorgamiento (201 + Location) y consulta.
 *
 * @author Mateo Criollo
 */
@Path("creditos")
@Produces(MediaType.APPLICATION_JSON)
public class CreditoRecurso {

    @Inject
    private ServicioCredito servicio;

    @Context
    private UriInfo uriInfo;

    @GET
    @Path("simulacion")
    public List<Cuota> simular(@QueryParam("monto") BigDecimal monto, @QueryParam("cuotas") int cuotas)
            throws ExcepcionServicio {
        return servicio.simular(monto, cuotas);
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response otorgar(SolicitudCreditoDto solicitud) throws ExcepcionServicio {
        if (solicitud == null) {
            throw new ExcepcionServicio(CodigoError.DATA_001);
        }
        Credito credito = servicio.otorgar(solicitud.cedula, solicitud.monto, solicitud.plazoMeses,
                solicitud.referencia);
        return Response.created(uriInfo.getAbsolutePathBuilder().path(String.valueOf(credito.codigo())).build())
                .entity(credito).build();
    }

    @GET
    @Path("{codigo: \\d+}")
    public Credito credito(@PathParam("codigo") int codigo) throws ExcepcionServicio {
        return servicio.credito(codigo);
    }
}
