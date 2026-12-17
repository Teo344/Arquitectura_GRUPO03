package ec.edu.monster.controladores.recursos;

import ec.edu.monster.modelo.Roles;
import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.servicios.ServicioCatalogo;
import ec.edu.monster.vista.Mapeador;
import ec.edu.monster.vista.RespuestaDto;
import ec.edu.monster.vista.SolicitudEstadioDto;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;

/**
 * CRUD de estadios: consultar con cualquier sesión, modificar solo el ADMIN.
 *
 * @author carlo
 */
@Path("estadios")
@Protegido
@RequestScoped
public class EstadioRecurso extends RecursoBase {

    @Inject
    private ServicioCatalogo servicio;

    @GET
    public RespuestaDto listar() {
        return RespuestaDto.ok(servicio.estadios().stream().map(Mapeador::estadio).toList());
    }

    @GET
    @Path("{codigo}")
    public RespuestaDto buscar(@PathParam("codigo") String codigo) {
        return RespuestaDto.ok(Mapeador.estadio(servicio.estadio(codigo)));
    }

    @POST
    @Protegido(Roles.ADMIN)
    public RespuestaDto crear(SolicitudEstadioDto s) {
        return RespuestaDto.ok(Mapeador.estadio(servicio.guardarEstadio(null, cuerpo(s))), "Estadio creado");
    }

    @PUT
    @Path("{codigo}")
    @Protegido(Roles.ADMIN)
    public RespuestaDto actualizar(@PathParam("codigo") String codigo, SolicitudEstadioDto s) {
        return RespuestaDto.ok(Mapeador.estadio(servicio.guardarEstadio(codigo, cuerpo(s))), "Estadio actualizado");
    }

    @DELETE
    @Path("{codigo}")
    @Protegido(Roles.ADMIN)
    public RespuestaDto eliminar(@PathParam("codigo") String codigo) {
        servicio.eliminarEstadio(codigo);
        return RespuestaDto.ok(null, "Estadio eliminado");
    }
}
