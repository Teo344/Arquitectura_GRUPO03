package ec.edu.monster.controladores.recursos;

import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.servicios.ServicioConversion;
import ec.edu.monster.vista.RespuestaDto;
import ec.edu.monster.vista.RespuestaMapeador;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

/**
 * Conversión de monedas con Frankfurter, hecha en el servidor (RF-09, ambos roles) y saldos del
 * cliente convertidos a otra moneda (RF-10). Si la API no responde se usa la tasa anterior con
 * advertencia; sin tasa anterior, EXT-001 (503).
 *
 * @author carlo
 */
@Path("conversion")
@Protegido
@Produces(MediaType.APPLICATION_JSON)
public class ConversionRecurso {

    @Inject
    private ServicioConversion servicioConversion;

    @Inject
    private RespuestaMapeador mapeador;

    @Context
    private HttpServletRequest peticion;

    /** GET /conversion?importe=100&amp;origen=USD&amp;destino=PEN */
    @GET
    public RespuestaDto convertir(@QueryParam("importe") String importe, @QueryParam("origen") String origen,
            @QueryParam("destino") String destino) throws ExcepcionServicio {
        return mapeador.deConversion(servicioConversion.convertir(Parametros.sesion(peticion),
                Parametros.decimal(importe), origen, destino));
    }

    /** GET /conversion/saldos?destino=EUR */
    @GET
    @Path("saldos")
    public RespuestaDto convertirSaldos(@QueryParam("destino") String destino) throws ExcepcionServicio {
        return mapeador.deSaldosConvertidos(servicioConversion.convertirSaldos(Parametros.sesion(peticion), destino));
    }
}
