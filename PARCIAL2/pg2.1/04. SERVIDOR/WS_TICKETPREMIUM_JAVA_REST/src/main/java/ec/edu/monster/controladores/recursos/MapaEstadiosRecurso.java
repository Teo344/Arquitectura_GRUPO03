package ec.edu.monster.controladores.recursos;

import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.servicios.ServicioMapaEstadios;
import ec.edu.monster.vista.RespuestaDto;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;

/**
 * Mapa de estadios y rutas en auto con OSRM.
 * <pre>
 *   GET /api/mapa-estadios/estadios
 *   GET /api/mapa-estadios/ruta?estadio=EST-001&amp;lat=19.43&amp;lon=-99.07
 * </pre>
 *
 * @author carlo
 */
@Path("mapa-estadios")
@Protegido
@RequestScoped
public class MapaEstadiosRecurso extends RecursoBase {

    @Inject
    private ServicioMapaEstadios servicio;

    @GET
    @Path("estadios")
    public RespuestaDto estadios() {
        return RespuestaDto.ok(servicio.estadios());
    }

    @GET
    @Path("ruta")
    public RespuestaDto ruta(@QueryParam("estadio") String estadio, @QueryParam("lat") String lat, @QueryParam("lon") String lon) {
        return RespuestaDto.ok(servicio.calcularRuta(estadio, lat, lon));
    }
}
