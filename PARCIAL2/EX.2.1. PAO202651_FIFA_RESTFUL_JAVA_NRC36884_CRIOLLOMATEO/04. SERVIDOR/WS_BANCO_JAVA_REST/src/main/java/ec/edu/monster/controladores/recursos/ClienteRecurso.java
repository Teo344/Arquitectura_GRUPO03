package ec.edu.monster.controladores.recursos;

import ec.edu.monster.modelo.Cuenta;
import ec.edu.monster.modelo.EvaluacionCredito;
import ec.edu.monster.modelo.MontoMaximo;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.servicios.ServicioCredito;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

/**
 * Consultas de clientes del banco. Solo traduce HTTP al servicio.
 *
 * @author Mateo Criollo
 */
@Path("clientes")
@Produces(MediaType.APPLICATION_JSON)
public class ClienteRecurso {

    @Inject
    private ServicioCredito servicio;

    @GET
    @Path("sujeto-credito")
    public EvaluacionCredito sujetoCredito(@QueryParam("cedula") String cedula) throws ExcepcionServicio {
        return servicio.evaluar(cedula);
    }

    @GET
    @Path("{cedula}/monto-maximo")
    public MontoMaximo montoMaximo(@PathParam("cedula") String cedula) throws ExcepcionServicio {
        return servicio.montoMaximo(cedula);
    }

    @GET
    @Path("{cedula}/cuentas")
    public List<Cuenta> cuentas(@PathParam("cedula") String cedula) throws ExcepcionServicio {
        return servicio.cuentas(cedula);
    }
}
