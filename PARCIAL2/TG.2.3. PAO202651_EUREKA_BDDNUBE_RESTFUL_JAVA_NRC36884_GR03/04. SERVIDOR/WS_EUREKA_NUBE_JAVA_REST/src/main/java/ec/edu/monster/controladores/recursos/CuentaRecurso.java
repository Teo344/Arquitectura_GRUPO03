package ec.edu.monster.controladores.recursos;

import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.servicios.ServicioCuenta;
import ec.edu.monster.vista.RespuestaDto;
import ec.edu.monster.vista.RespuestaMapeador;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

/**
 * Cuentas (RF-03, RF-04 y RF-08). El cliente solo ve sus cuentas: una ajena responde CTA-001 (404),
 * igual que una inexistente. /cuentas/mias es literal y JAX-RS lo prefiere a /cuentas/{cuenta}.
 *
 * @author carlo
 */
@Path("cuentas")
@Protegido
@Produces(MediaType.APPLICATION_JSON)
public class CuentaRecurso {

    @Inject
    private ServicioCuenta servicioCuenta;

    @Inject
    private RespuestaMapeador mapeador;

    @Context
    private HttpServletRequest peticion;

    @GET
    @Path("mias")
    public RespuestaDto listarMisCuentas() throws ExcepcionServicio {
        return mapeador.deMisCuentas(servicioCuenta.listarMisCuentas(Parametros.sesion(peticion)));
    }

    @GET
    @Path("{cuenta}")
    public RespuestaDto consultarCuenta(@PathParam("cuenta") String cuenta) throws ExcepcionServicio {
        return mapeador.deCuenta(servicioCuenta.consultarCuenta(Parametros.sesion(peticion), cuenta));
    }

    @GET
    @Path("{cuenta}/movimientos")
    public RespuestaDto consultarMovimientos(@PathParam("cuenta") String cuenta) throws ExcepcionServicio {
        return mapeador.deMovimientos(servicioCuenta.consultarMovimientos(Parametros.sesion(peticion), cuenta));
    }
}
