package ec.edu.monster.controladores.recursos;

import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.servicios.ServicioConversion;
import ec.edu.monster.servicios.ServicioValidacion;
import ec.edu.monster.vista.RespuestaDto;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;
import java.util.Map;

/**
 * Conversión de moneda con Frankfurter.
 * <pre>
 *   GET /api/conversion?importe=202.40&amp;destino=MXN&amp;origen=USD   sin origen, desde la moneda base
 *   GET /api/conversion/monedas
 * </pre>
 *
 * @author carlo
 */
@Path("conversion")
@Protegido
@RequestScoped
public class ConversionRecurso extends RecursoBase {

    private final ServicioValidacion validacion = new ServicioValidacion();

    @Inject
    private ServicioConversion servicio;

    @GET
    public RespuestaDto convertir(@QueryParam("importe") String importe, @QueryParam("origen") String origen,
            @QueryParam("destino") String destino) {
        return RespuestaDto.ok(servicio.convertir(validacion.validarImporteTexto(importe),
                ServicioValidacion.vacio(origen) ? servicio.getMonedaBase() : origen, destino));
    }

    @GET
    @Path("monedas")
    public RespuestaDto monedas() {
        return RespuestaDto.ok(Map.of("monedaBase", servicio.getMonedaBase(), "monedas", servicio.getMonedas(),
                "detalle", servicio.detalleMonedas()));
    }
}
