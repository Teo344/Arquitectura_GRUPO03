package ec.edu.monster.controladores.recursos;

import ec.edu.monster.modelo.Asiento;
import ec.edu.monster.modelo.Localidad;
import ec.edu.monster.modelo.Partido;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.servicios.ServicioFederacion;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

/**
 * Partidos de la Federación. Solo traduce HTTP al servicio.
 *
 * @author Mateo Criollo
 */
@Path("partidos")
@Produces(MediaType.APPLICATION_JSON)
public class PartidoRecurso {

    @Inject
    private ServicioFederacion servicio;

    @GET
    public List<Partido> disponibles() throws ExcepcionServicio {
        return servicio.partidosDisponibles();
    }

    @GET
    @Path("{codigo}/localidades")
    public List<Localidad> localidades(@PathParam("codigo") String codigo) throws ExcepcionServicio {
        return servicio.localidades(codigo);
    }

    @GET
    @Path("{codigo}/asientos")
    public List<Asiento> asientos(@PathParam("codigo") String codigo) throws ExcepcionServicio {
        return servicio.asientos(codigo);
    }
}
