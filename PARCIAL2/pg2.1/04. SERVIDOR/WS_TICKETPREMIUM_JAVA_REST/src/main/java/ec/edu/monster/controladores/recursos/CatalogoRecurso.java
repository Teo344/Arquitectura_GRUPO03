package ec.edu.monster.controladores.recursos;

import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.servicios.ServicioCarrito;
import ec.edu.monster.vista.RespuestaDto;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import java.util.concurrent.CompletionStage;

/**
 * Partidos a la venta.
 * <pre>
 *   GET /api/catalogo/partidos
 *   GET /api/catalogo/partidos/{codigo}           localidades con precio y disponibilidad
 *   GET /api/catalogo/partidos/{codigo}/asientos  además, el mapa de asientos
 * </pre>
 *
 * @author carlo
 */
@Path("catalogo/partidos")
@Protegido
@RequestScoped
public class CatalogoRecurso extends RecursoBase {

    @Inject
    private ServicioCarrito servicio;

    @GET
    public CompletionStage<RespuestaDto> listar() {
        return aparte(sesion -> RespuestaDto.ok(servicio.partidosEnVenta()));
    }

    @GET
    @Path("{codigo}")
    public CompletionStage<RespuestaDto> buscar(@PathParam("codigo") String codigo) {
        return aparte(sesion -> RespuestaDto.ok(servicio.mapa(codigo, sesion, false)));
    }

    @GET
    @Path("{codigo}/asientos")
    public CompletionStage<RespuestaDto> asientos(@PathParam("codigo") String codigo) {
        return aparte(sesion -> RespuestaDto.ok(servicio.mapa(codigo, sesion, true)));
    }
}
