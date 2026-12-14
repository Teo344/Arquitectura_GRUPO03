package ec.edu.monster.controladores.recursos;

import ec.edu.monster.modelo.Conversion;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.servicios.ServicioConversion;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import java.math.BigDecimal;

/**
 * Conversión de un monto en dólares a otra moneda (público).
 *
 * @author Mateo Criollo
 */
@Path("conversiones")
@Produces(MediaType.APPLICATION_JSON)
public class ConversionRecurso {

    @Inject
    private ServicioConversion servicio;

    @GET
    public Conversion convertir(@QueryParam("monto") BigDecimal monto, @QueryParam("a") String moneda)
            throws ExcepcionServicio {
        return servicio.convertir(monto, moneda);
    }
}
