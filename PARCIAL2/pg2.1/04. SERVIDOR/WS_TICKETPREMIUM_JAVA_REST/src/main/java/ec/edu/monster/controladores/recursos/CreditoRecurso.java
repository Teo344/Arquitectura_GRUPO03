package ec.edu.monster.controladores.recursos;

import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.servicios.ServicioVenta;
import ec.edu.monster.vista.RespuestaDto;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;
import java.util.concurrent.CompletionStage;

/**
 * Créditos en el Banco del cliente de la sesión (el ADMIN puede indicar ?cedula=).
 *
 * @author carlo
 */
@Path("creditos")
@Protegido
@RequestScoped
public class CreditoRecurso extends RecursoBase {

    @Inject
    private ServicioVenta servicio;

    @GET
    public CompletionStage<RespuestaDto> listar(@QueryParam("cedula") String cedula) {
        return aparte(sesion -> RespuestaDto.ok(servicio.creditos(sesion, cedula)));
    }
}
