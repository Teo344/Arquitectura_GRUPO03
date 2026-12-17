package ec.edu.monster.controladores.recursos;

import ec.edu.monster.modelo.Roles;
import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.servicios.ServicioCatalogo;
import ec.edu.monster.vista.RespuestaDto;
import ec.edu.monster.vista.SolicitudLocalidadDto;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;

/**
 * CRUD de localidades (GET ?estadio= filtra por estadio): consultar con cualquier sesión, modificar
 * solo el ADMIN.
 *
 * @author carlo
 */
@Path("localidades")
@Protegido
@RequestScoped
public class LocalidadRecurso extends RecursoBase {

    @Inject
    private ServicioCatalogo servicio;

    @GET
    public RespuestaDto listar(@QueryParam("estadio") String estadio) {
        return RespuestaDto.ok(servicio.localidades(estadio));
    }

    @GET
    @Path("{codigo}")
    public RespuestaDto buscar(@PathParam("codigo") String codigo) {
        return RespuestaDto.ok(servicio.localidad(codigo));
    }

    @POST
    @Protegido(Roles.ADMIN)
    public RespuestaDto crear(SolicitudLocalidadDto s) {
        return RespuestaDto.ok(servicio.guardarLocalidad(null, cuerpo(s)), "Localidad creada");
    }

    @PUT
    @Path("{codigo}")
    @Protegido(Roles.ADMIN)
    public RespuestaDto actualizar(@PathParam("codigo") String codigo, SolicitudLocalidadDto s) {
        return RespuestaDto.ok(servicio.guardarLocalidad(codigo, cuerpo(s)), "Localidad actualizada");
    }

    @DELETE
    @Path("{codigo}")
    @Protegido(Roles.ADMIN)
    public RespuestaDto eliminar(@PathParam("codigo") String codigo) {
        servicio.eliminarLocalidad(codigo);
        return RespuestaDto.ok(null, "Localidad eliminada");
    }
}
