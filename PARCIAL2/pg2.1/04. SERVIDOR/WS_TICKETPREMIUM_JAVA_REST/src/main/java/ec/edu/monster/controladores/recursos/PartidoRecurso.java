package ec.edu.monster.controladores.recursos;

import ec.edu.monster.modelo.Roles;
import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.servicios.ServicioCatalogo;
import ec.edu.monster.vista.Mapeador;
import ec.edu.monster.vista.PartidoDto;
import ec.edu.monster.vista.RespuestaDto;
import ec.edu.monster.vista.SolicitudPartidoDto;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import java.util.concurrent.CompletionStage;

/**
 * CRUD de partidos, sincronizado con la Federación: consultar con cualquier sesión, modificar solo el
 * ADMIN.
 *
 * @author carlo
 */
@Path("partidos")
@Protegido
@RequestScoped
public class PartidoRecurso extends RecursoBase {

    @Inject
    private ServicioCatalogo servicio;

    @GET
    public RespuestaDto listar() {
        return RespuestaDto.ok(servicio.partidos().stream().map(Mapeador::partido).toList());
    }

    @GET
    @Path("{codigo}")
    public RespuestaDto buscar(@PathParam("codigo") String codigo) {
        return RespuestaDto.ok(servicio.partido(codigo));
    }

    @POST
    @Protegido(Roles.ADMIN)
    public CompletionStage<RespuestaDto> crear(SolicitudPartidoDto s) {
        cuerpo(s);
        return aparte(sesion -> {
            PartidoDto partido = servicio.guardarPartido(null, s);
            return RespuestaDto.ok(partido, "Partido creado con " + partido.asientos + " asientos");
        });
    }

    @PUT
    @Path("{codigo}")
    @Protegido(Roles.ADMIN)
    public CompletionStage<RespuestaDto> actualizar(@PathParam("codigo") String codigo, SolicitudPartidoDto s) {
        cuerpo(s);
        return aparte(sesion -> RespuestaDto.ok(servicio.guardarPartido(codigo, s), "Partido actualizado"));
    }

    @DELETE
    @Path("{codigo}")
    @Protegido(Roles.ADMIN)
    public CompletionStage<RespuestaDto> eliminar(@PathParam("codigo") String codigo) {
        return aparte(sesion -> {
            servicio.eliminarPartido(codigo);
            return RespuestaDto.ok(null, "Partido eliminado");
        });
    }
}
