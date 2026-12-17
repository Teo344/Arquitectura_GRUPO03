package ec.edu.monster.controladores.recursos;

import ec.edu.monster.servicios.ServicioDisponibilidad;
import ec.edu.monster.servicios.ServicioPartido;
import ec.edu.monster.vista.Mapeador;
import ec.edu.monster.vista.RespuestaDto;
import ec.edu.monster.vista.SolicitudDisponibilidadDto;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;

/**
 * Consulta de una localidad y cambios de su disponibilidad (punto 5 y su compensación).
 * <pre>
 *   GET  /api/localidades/{codigo}
 *   POST /api/localidades/{codigo}/decrementar  {cantidad, referencia}
 *   POST /api/localidades/{codigo}/reintegrar   {referencia}
 * </pre>
 *
 * @author carlo
 */
@Path("localidades/{codigo}")
@RequestScoped
public class LocalidadRecurso {

    @Inject
    private ServicioPartido servicioPartido;

    @Inject
    private ServicioDisponibilidad servicioDisponibilidad;

    @GET
    public RespuestaDto localidad(@PathParam("codigo") String codigo) {
        return RespuestaDto.ok(Mapeador.localidad(servicioPartido.localidad(codigo)));
    }

    /** Repetir la misma referencia no descuenta otra vez. */
    @POST
    @Path("decrementar")
    public RespuestaDto decrementar(@PathParam("codigo") String codigo, SolicitudDisponibilidadDto solicitud) {
        SolicitudDisponibilidadDto s = solicitud == null ? new SolicitudDisponibilidadDto() : solicitud;
        return RespuestaDto.ok(Mapeador.disponibilidad(servicioDisponibilidad.decrementar(codigo, s.cantidad, s.referencia)),
                "Disponibilidad decrementada");
    }

    /** Devuelve lo que se descontó con esa referencia (la venta no se completó). */
    @POST
    @Path("reintegrar")
    public RespuestaDto reintegrar(@PathParam("codigo") String codigo, SolicitudDisponibilidadDto solicitud) {
        SolicitudDisponibilidadDto s = solicitud == null ? new SolicitudDisponibilidadDto() : solicitud;
        return RespuestaDto.ok(Mapeador.disponibilidad(servicioDisponibilidad.reintegrar(codigo, s.referencia)),
                "Disponibilidad reintegrada");
    }
}
