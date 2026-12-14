package ec.edu.monster.controladores.recursos;

import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.servicios.ServicioCrud;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.util.List;

/**
 * Controlador REST del CRUD de un catálogo (patrón MVC: el modelo es la
 * entidad y su DAO, la vista es el JSON). Consultar es público; crear,
 * modificar y eliminar solo los puede un ADMIN.
 *
 * @param <T> la entidad del catálogo
 * @author Mateo Criollo
 */
@Produces(MediaType.APPLICATION_JSON)
public abstract class CrudRecurso<T> {

    @Context
    private UriInfo uriInfo;

    protected abstract ServicioCrud<T> servicio();

    protected abstract String clave(T entidad);

    @GET
    public List<T> listar() throws ExcepcionServicio {
        return servicio().listar();
    }

    @GET
    @Path("{codigo}")
    public T buscar(@PathParam("codigo") String codigo) throws ExcepcionServicio {
        return servicio().buscar(codigo);
    }

    @POST
    @Protegido(admin = true)
    @Consumes(MediaType.APPLICATION_JSON)
    public Response crear(T entidad) throws ExcepcionServicio {
        T creada = servicio().crear(entidad);
        return Response.created(uriInfo.getAbsolutePathBuilder().path(clave(creada)).build()).entity(creada).build();
    }

    @PUT
    @Path("{codigo}")
    @Protegido(admin = true)
    @Consumes(MediaType.APPLICATION_JSON)
    public T actualizar(@PathParam("codigo") String codigo, T entidad) throws ExcepcionServicio {
        return servicio().actualizar(codigo, entidad);
    }

    @DELETE
    @Path("{codigo}")
    @Protegido(admin = true)
    public Response eliminar(@PathParam("codigo") String codigo) throws ExcepcionServicio {
        servicio().eliminar(codigo);
        return Response.noContent().build();
    }
}
