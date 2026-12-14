package ec.edu.monster.controladores.recursos;

import ec.edu.monster.modelo.Reserva;
import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.seguridad.Sesiones;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.servicios.ServicioReserva;
import ec.edu.monster.vista.SolicitudReservaDto;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

/**
 * Carrito: reservas temporales de asientos del usuario.
 *
 * @author Mateo Criollo
 */
@Path("reservas")
@Protegido
@Produces(MediaType.APPLICATION_JSON)
public class ReservaRecurso {

    @Inject
    private ServicioReserva servicio;

    @Context
    private HttpServletRequest peticion;

    @GET
    public List<Reserva> mias() throws ExcepcionServicio {
        return servicio.misReservas(Sesiones.de(peticion));
    }

    /**
     * Devuelve todas las reservas vigentes del usuario.
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public List<Reserva> reservar(SolicitudReservaDto solicitud) throws ExcepcionServicio {
        return servicio.reservar(Sesiones.de(peticion), solicitud == null ? null : solicitud.asientos);
    }

    @DELETE
    @Path("{asiento}")
    public Response liberar(@PathParam("asiento") String asiento) throws ExcepcionServicio {
        servicio.liberar(Sesiones.de(peticion), asiento);
        return Response.noContent().build();
    }
}
