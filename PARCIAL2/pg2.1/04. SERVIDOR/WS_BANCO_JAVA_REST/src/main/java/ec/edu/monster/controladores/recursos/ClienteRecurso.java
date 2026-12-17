package ec.edu.monster.controladores.recursos;

import ec.edu.monster.servicios.ServicioCredito;
import ec.edu.monster.vista.Mapeador;
import ec.edu.monster.vista.RespuestaDto;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;

/**
 * Verificación de sujeto de crédito, monto máximo y cuentas de un cliente.
 * <pre>
 *   GET /api/clientes/{cedula}/sujeto-credito  las 4 reglas del PDF; si no lo es, los motivos
 *   GET /api/clientes/{cedula}/monto-maximo
 *   GET /api/clientes/{cedula}/cuentas
 * </pre>
 *
 * @author carlo
 */
@Path("clientes/{cedula}")
@RequestScoped
public class ClienteRecurso {

    @Inject
    private ServicioCredito servicio;

    @GET
    @Path("sujeto-credito")
    public RespuestaDto sujetoCredito(@PathParam("cedula") String cedula) {
        return RespuestaDto.ok(Mapeador.evaluacion(servicio.evaluar(cedula)));
    }

    @GET
    @Path("monto-maximo")
    public RespuestaDto montoMaximo(@PathParam("cedula") String cedula) {
        return RespuestaDto.ok(Mapeador.montoMaximo(servicio.montoMaximo(cedula)));
    }

    @GET
    @Path("cuentas")
    public RespuestaDto cuentas(@PathParam("cedula") String cedula) {
        return RespuestaDto.ok(servicio.cuentas(cedula).stream().map(Mapeador::cuenta).toList());
    }
}
