package ec.edu.monster.controladores.recursos;

import ec.edu.monster.modelo.Roles;
import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.servicios.ServicioCatalogo;
import ec.edu.monster.vista.RespuestaDto;
import ec.edu.monster.vista.SolicitudPaisDto;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;

/**
 * CRUD de países: consultar con cualquier sesión, modificar solo el ADMIN.
 *
 * @author carlo
 */
@Path("paises")
@Protegido
@RequestScoped
public class PaisRecurso extends RecursoBase {

    @Inject
    private ServicioCatalogo servicio;

    @GET
    public RespuestaDto listar() {
        return RespuestaDto.ok(servicio.paises());
    }

    @GET
    @Path("{codigo}")
    public RespuestaDto buscar(@PathParam("codigo") String codigo) {
        return RespuestaDto.ok(servicio.pais(codigo));
    }

    @POST
    @Protegido(Roles.ADMIN)
    public RespuestaDto crear(SolicitudPaisDto s) {
        return RespuestaDto.ok(servicio.guardarPais(null, cuerpo(s)), "País creado");
    }

    @PUT
    @Path("{codigo}")
    @Protegido(Roles.ADMIN)
    public RespuestaDto actualizar(@PathParam("codigo") String codigo, SolicitudPaisDto s) {
        return RespuestaDto.ok(servicio.guardarPais(codigo, cuerpo(s)), "País actualizado");
    }

    @DELETE
    @Path("{codigo}")
    @Protegido(Roles.ADMIN)
    public RespuestaDto eliminar(@PathParam("codigo") String codigo) {
        servicio.eliminarPais(codigo);
        return RespuestaDto.ok(null, "País eliminado");
    }
}
