package ec.edu.monster.controladores.recursos;

import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.servicios.ServicioVenta;
import ec.edu.monster.vista.RespuestaDto;
import ec.edu.monster.vista.SolicitudCuotaDto;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import java.util.concurrent.CompletionStage;

/**
 * Créditos en el Banco del cliente de la sesión (el ADMIN puede indicar ?cedula=).
 * <pre>
 *   GET  /api/creditos?cedula=...
 *   GET  /api/creditos/{codigo}                          con la tabla de amortización
 *   POST /api/creditos/{codigo}/cuotas/{numero}/pagar    {cuentaOrigen}
 * </pre>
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

    @GET
    @Path("{codigo: [0-9]{1,9}}")
    public CompletionStage<RespuestaDto> buscar(@PathParam("codigo") int codigo) {
        return aparte(sesion -> RespuestaDto.ok(servicio.credito(sesion, codigo)));
    }

    @POST
    @Path("{codigo: [0-9]{1,9}}/cuotas/{numero: [0-9]{1,2}}/pagar")
    public CompletionStage<RespuestaDto> pagarCuota(@PathParam("codigo") int codigo, @PathParam("numero") int numero, SolicitudCuotaDto s) {
        cuerpo(s);
        return aparte(sesion -> RespuestaDto.ok(servicio.pagarCuota(sesion, codigo, numero, s.cuentaOrigen), "Cuota pagada"));
    }
}
