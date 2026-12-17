package ec.edu.monster.controladores.recursos;

import ec.edu.monster.modelo.Roles;
import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.servicios.ServicioVenta;
import ec.edu.monster.vista.RespuestaDto;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;

/**
 * GET /api/reportes/ventas/{partido}: resumen de ventas de un partido, solo para el ADMIN.
 *
 * @author carlo
 */
@Path("reportes")
@Protegido(Roles.ADMIN)
@RequestScoped
public class ReporteRecurso extends RecursoBase {

    @Inject
    private ServicioVenta servicio;

    @GET
    @Path("ventas/{partido}")
    public RespuestaDto ventas(@PathParam("partido") String partido) {
        return RespuestaDto.ok(servicio.reporte(partido));
    }
}
