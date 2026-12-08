package ec.edu.monster.controladores.recursos;

import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.servicios.ServicioAgencia;
import ec.edu.monster.vista.RespuestaDto;
import ec.edu.monster.vista.RespuestaMapeador;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

/**
 * Agencias activas (RF-11) y ruta desde la ubicación del usuario con OSRM (RF-12): alternativas,
 * la más rápida, la más corta y los pasos en español. AGE-001 (404) si la agencia no está activa;
 * EXT-002 (503) si OSRM no responde.
 *
 * @author carlo
 */
@Path("agencias")
@Protegido
@Produces(MediaType.APPLICATION_JSON)
public class AgenciaRecurso {

    @Inject
    private ServicioAgencia servicioAgencia;

    @Inject
    private RespuestaMapeador mapeador;

    @Context
    private HttpServletRequest peticion;

    @GET
    public RespuestaDto listarAgencias() throws ExcepcionServicio {
        return mapeador.deAgencias(servicioAgencia.listarAgencias(Parametros.sesion(peticion)));
    }

    /** GET /agencias/AGE001/ruta?lat=-0.1807&amp;lon=-78.4844 */
    @GET
    @Path("{codigo}/ruta")
    public RespuestaDto calcularRuta(@PathParam("codigo") String codigo, @QueryParam("lat") String latitud,
            @QueryParam("lon") String longitud) throws ExcepcionServicio {
        return mapeador.deRuta(servicioAgencia.calcularRuta(Parametros.sesion(peticion), codigo,
                Parametros.decimal(latitud), Parametros.decimal(longitud)));
    }
}
