package ec.edu.monster.controladores.recursos;

import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Decremento;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.servicios.ServicioFederacion;
import ec.edu.monster.vista.SolicitudDecrementoDto;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/**
 * Decremento de la disponibilidad de una localidad (venta de asientos).
 *
 * @author Mateo Criollo
 */
@Path("localidades")
@Produces(MediaType.APPLICATION_JSON)
public class LocalidadRecurso {

    @Inject
    private ServicioFederacion servicio;

    @POST
    @Path("{codigo}/decrementos")
    @Consumes(MediaType.APPLICATION_JSON)
    public Decremento decrementar(@PathParam("codigo") String codigo, SolicitudDecrementoDto solicitud)
            throws ExcepcionServicio {
        if (solicitud == null) {
            throw new ExcepcionServicio(CodigoError.DATA_001);
        }
        return servicio.decrementar(codigo, solicitud.cantidad, solicitud.asientos);
    }
}
