package ec.edu.monster.controladores.recursos;

import ec.edu.monster.modelo.Roles;
import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.servicios.ServicioCatalogo;
import ec.edu.monster.vista.Mapeador;
import ec.edu.monster.vista.RespuestaDto;
import ec.edu.monster.vista.SolicitudClienteDto;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;

/**
 * CRUD de clientes, solo para el ADMIN.
 *
 * @author carlo
 */
@Path("clientes")
@Protegido(Roles.ADMIN)
@RequestScoped
public class ClienteRecurso extends RecursoBase {

    @Inject
    private ServicioCatalogo servicio;

    @GET
    public RespuestaDto listar() {
        return RespuestaDto.ok(servicio.clientes().stream().map(Mapeador::cliente).toList());
    }

    @GET
    @Path("{cedula}")
    public RespuestaDto buscar(@PathParam("cedula") String cedula) {
        return RespuestaDto.ok(Mapeador.cliente(servicio.cliente(cedula)));
    }

    @POST
    public RespuestaDto crear(SolicitudClienteDto s) {
        return RespuestaDto.ok(Mapeador.cliente(servicio.guardarCliente(null, cuerpo(s))), "Cliente creado");
    }

    @PUT
    @Path("{cedula}")
    public RespuestaDto actualizar(@PathParam("cedula") String cedula, SolicitudClienteDto s) {
        servicio.exigirNoBloquearse(cedula, cuerpo(s), sesion().cedula());
        return RespuestaDto.ok(Mapeador.cliente(servicio.guardarCliente(cedula, s)), "Cliente actualizado");
    }

    @DELETE
    @Path("{cedula}")
    public RespuestaDto eliminar(@PathParam("cedula") String cedula) {
        servicio.eliminarCliente(cedula, sesion().cedula());
        return RespuestaDto.ok(null, "Cliente eliminado");
    }
}
