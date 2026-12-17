package ec.edu.monster.controladores.recursos;

import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.servicios.ServicioVenta;
import ec.edu.monster.vista.RespuestaDto;
import ec.edu.monster.vista.SolicitudCompraDto;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import java.util.concurrent.CompletionStage;

/**
 * Compra de los asientos del carrito y consulta de facturas.
 * <pre>
 *   POST /api/facturas/simulacion            {formaPago, plazoMeses, clienteCedula, moneda}
 *   POST /api/facturas                       lo mismo más los ocupantes
 *   GET  /api/facturas?cedula=...            el filtro es para el ADMIN
 *   GET  /api/facturas/{numero}?moneda=EUR
 *   GET  /api/facturas/{numero}/amortizacion
 * </pre>
 *
 * @author carlo
 */
@Path("facturas")
@Protegido
@RequestScoped
public class FacturaRecurso extends RecursoBase {

    @Inject
    private ServicioVenta servicio;

    @POST
    @Path("simulacion")
    public CompletionStage<RespuestaDto> simular(SolicitudCompraDto s) {
        cuerpo(s);
        return aparte(sesion -> RespuestaDto.ok(servicio.simular(sesion, s)));
    }

    @POST
    public CompletionStage<RespuestaDto> comprar(SolicitudCompraDto s) {
        cuerpo(s);
        return aparte(sesion -> RespuestaDto.ok(servicio.comprar(sesion, s), "Factura generada"));
    }

    @GET
    public CompletionStage<RespuestaDto> listar(@QueryParam("cedula") String cedula) {
        return aparte(sesion -> RespuestaDto.ok(servicio.facturas(sesion, cedula)));
    }

    @GET
    @Path("{numero}")
    public CompletionStage<RespuestaDto> buscar(@PathParam("numero") String numero, @QueryParam("moneda") String moneda) {
        return aparte(sesion -> RespuestaDto.ok(servicio.factura(numero, sesion, moneda)));
    }

    @GET
    @Path("{numero}/amortizacion")
    public CompletionStage<RespuestaDto> amortizacion(@PathParam("numero") String numero) {
        return aparte(sesion -> RespuestaDto.ok(servicio.amortizacion(numero, sesion)));
    }
}
