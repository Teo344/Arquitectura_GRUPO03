package ec.edu.monster.controladores.recursos;

import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.servicios.ServicioVenta;
import ec.edu.monster.vista.RespuestaDto;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import java.util.concurrent.CompletionStage;

/**
 * Cuentas en el Banco del cliente de la sesión, para pagar con QR.
 *
 * @author carlo
 */
@Path("cuentas-bancarias")
@Protegido
@RequestScoped
public class CuentaBancariaRecurso extends RecursoBase {

    @Inject
    private ServicioVenta servicio;

    @GET
    public CompletionStage<RespuestaDto> listar() {
        return aparte(sesion -> RespuestaDto.ok(servicio.cuentasBancarias(sesion)));
    }
}
