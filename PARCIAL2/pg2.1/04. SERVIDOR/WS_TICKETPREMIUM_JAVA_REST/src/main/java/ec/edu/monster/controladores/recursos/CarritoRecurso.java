package ec.edu.monster.controladores.recursos;

import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.servicios.ServicioCarrito;
import ec.edu.monster.vista.RespuestaDto;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import java.util.concurrent.CompletionStage;

/**
 * Carrito de la sesión: reservar, quitar y vaciar. Todas responden el carrito.
 * <pre>
 *   GET    /api/carrito
 *   POST   /api/carrito/asientos/{codigo}
 *   DELETE /api/carrito/asientos/{codigo}
 *   DELETE /api/carrito
 * </pre>
 *
 * @author carlo
 */
@Path("carrito")
@Protegido
@RequestScoped
public class CarritoRecurso extends RecursoBase {

    @Inject
    private ServicioCarrito servicio;

    @GET
    public CompletionStage<RespuestaDto> ver() {
        return aparte(sesion -> RespuestaDto.ok(servicio.ver(sesion)));
    }

    @POST
    @Path("asientos/{codigo}")
    public CompletionStage<RespuestaDto> agregar(@PathParam("codigo") String codigo) {
        return aparte(sesion -> RespuestaDto.ok(servicio.reservar(codigo, sesion), "Asiento reservado"));
    }

    @DELETE
    @Path("asientos/{codigo}")
    public CompletionStage<RespuestaDto> quitar(@PathParam("codigo") String codigo) {
        return aparte(sesion -> RespuestaDto.ok(servicio.quitar(codigo, sesion), "Asiento liberado"));
    }

    @DELETE
    public CompletionStage<RespuestaDto> vaciar() {
        return aparte(sesion -> RespuestaDto.ok(servicio.vaciar(sesion), "Carrito vacío"));
    }
}
