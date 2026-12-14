package ec.edu.monster.controladores.recursos;

import ec.edu.monster.modelo.ReporteVentas;
import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.servicios.ServicioPartidos;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/**
 * Reporte "Resumen de Ventas de un Partido" (solo ADMIN).
 *
 * @author Mateo Criollo
 */
@Path("reportes")
@Protegido(admin = true)
@Produces(MediaType.APPLICATION_JSON)
public class ReporteRecurso {

    @Inject
    private ServicioPartidos servicio;

    @GET
    @Path("ventas-partido/{codigo}")
    public ReporteVentas ventasPartido(@PathParam("codigo") String codigo) throws ExcepcionServicio {
        return servicio.reporte(codigo);
    }
}
