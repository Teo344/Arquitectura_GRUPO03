package ec.edu.monster.controladores.recursos;

import ec.edu.monster.modelo.CuentaBanco;
import ec.edu.monster.modelo.EvaluacionBanco;
import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.seguridad.Sesiones;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.servicios.ServicioFacturacion;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

/**
 * Lo que el usuario ve de su banco a través de TicketPremium (los clientes
 * nunca llaman al banco directamente): si es sujeto de crédito y sus cuentas.
 *
 * @author Mateo Criollo
 */
@Path("banca")
@Protegido
@Produces(MediaType.APPLICATION_JSON)
public class BancaRecurso {

    @Inject
    private ServicioFacturacion servicio;

    @Context
    private HttpServletRequest peticion;

    @GET
    @Path("evaluacion-credito")
    public EvaluacionBanco evaluacion() throws ExcepcionServicio {
        return servicio.evaluarCredito(Sesiones.de(peticion));
    }

    @GET
    @Path("cuentas")
    public List<CuentaBanco> cuentas() throws ExcepcionServicio {
        return servicio.cuentas(Sesiones.de(peticion));
    }
}
