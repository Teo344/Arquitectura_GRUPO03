package ec.edu.monster.controladores.recursos;

import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.servicios.ServicioPartido;
import ec.edu.monster.vista.Mapeador;
import ec.edu.monster.vista.RespuestaDto;
import ec.edu.monster.vista.SolicitudPartidoFifaDto;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotSupportedException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import java.util.Map;

/**
 * Partidos disponibles (punto 3) y sus localidades con disponibilidad (punto 4).
 * <pre>
 *   GET    /api/partidos                       partidos con fecha mayor o igual que la actual
 *   GET    /api/partidos/{codigo}
 *   GET    /api/partidos/{codigo}/localidades  localidades con disponibilidad mayor a cero y su precio
 *   POST   /api/partidos                       sincroniza un partido creado en TicketPremium
 *   PUT    /api/partidos/{codigo}
 *   DELETE /api/partidos/{codigo}
 * </pre>
 *
 * @author carlo
 */
@Path("partidos")
@RequestScoped
public class PartidoRecurso {

    @Inject
    private ServicioPartido servicio;

    @Context
    private HttpHeaders cabeceras;

    @GET
    public RespuestaDto disponibles() {
        return RespuestaDto.ok(servicio.disponibles().stream().map(Mapeador::partido).toList());
    }

    @GET
    @Path("{codigo}")
    public RespuestaDto partido(@PathParam("codigo") String codigo) {
        return RespuestaDto.ok(Mapeador.partido(servicio.partido(codigo)));
    }

    @GET
    @Path("{codigo}/localidades")
    public RespuestaDto localidades(@PathParam("codigo") String codigo) {
        return RespuestaDto.ok(servicio.localidades(codigo).stream().map(Mapeador::localidad).toList());
    }

    @POST
    public RespuestaDto crear(SolicitudPartidoFifaDto solicitud) {
        return RespuestaDto.ok(Mapeador.partido(servicio.sincronizar(cuerpo(solicitud))), "Partido sincronizado");
    }

    @PUT
    @Path("{codigo}")
    public RespuestaDto actualizar(@PathParam("codigo") String codigo, SolicitudPartidoFifaDto solicitud) {
        cuerpo(solicitud).codigo = codigo;
        return RespuestaDto.ok(Mapeador.partido(servicio.sincronizar(solicitud)), "Partido actualizado");
    }

    @DELETE
    @Path("{codigo}")
    public RespuestaDto eliminar(@PathParam("codigo") String codigo) {
        servicio.eliminar(codigo);
        return RespuestaDto.ok(Map.of("codigo", codigo), "Partido eliminado");
    }

    /** El cuerpo JSON es obligatorio: vacío responde DATA-001 (o HTTP-415 si ni siquiera se indicó su tipo). */
    private SolicitudPartidoFifaDto cuerpo(SolicitudPartidoFifaDto solicitud) {
        if (solicitud == null) {
            throw cabeceras.getMediaType() == null ? new NotSupportedException() : new ExcepcionServicio(CodigoError.DATA_001);
        }
        return solicitud;
    }
}
