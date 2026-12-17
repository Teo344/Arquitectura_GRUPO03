package ec.edu.monster.controladores.recursos;

import ec.edu.monster.servicios.ServicioCredito;
import ec.edu.monster.vista.Mapeador;
import ec.edu.monster.vista.RespuestaDto;
import ec.edu.monster.vista.SolicitudCreditoDto;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;

/**
 * Crédito directo: simulación, aprobación con tabla de amortización, consulta y anulación.
 * <pre>
 *   GET  /api/creditos/simulacion?monto=450.00&amp;plazo=6  cuota y tabla sin guardar (punto decimal)
 *   POST /api/creditos                                  {cedula, monto, plazoMeses, referencia}
 *   GET  /api/creditos?cedula=...                       créditos de un cliente, sin las cuotas
 *   GET  /api/creditos/{codigo}
 *   GET  /api/creditos/{codigo}/amortizacion
 *   PUT  /api/creditos/{codigo}/anular                  compensación de una venta no completada
 * </pre>
 *
 * @author carlo
 */
@Path("creditos")
@RequestScoped
public class CreditoRecurso {

    @Inject
    private ServicioCredito servicio;

    @GET
    @Path("simulacion")
    public RespuestaDto simular(@QueryParam("monto") String monto, @QueryParam("plazo") String plazo) {
        return RespuestaDto.ok(Mapeador.credito(servicio.simular(monto, plazo)));
    }

    @POST
    public RespuestaDto otorgar(SolicitudCreditoDto solicitud) {
        SolicitudCreditoDto s = solicitud == null ? new SolicitudCreditoDto() : solicitud;
        return RespuestaDto.ok(Mapeador.credito(servicio.otorgar(s.cedula, s.monto, s.plazoMeses, s.referencia)), "Crédito aprobado");
    }

    @GET
    public RespuestaDto deCliente(@QueryParam("cedula") String cedula) {
        return RespuestaDto.ok(servicio.deCliente(cedula).stream().map(Mapeador::creditoSinCuotas).toList());
    }

    @GET
    @Path("{codigo: -?[0-9]+}")
    public RespuestaDto consultar(@PathParam("codigo") int codigo) {
        return RespuestaDto.ok(Mapeador.credito(servicio.consultar(codigo)));
    }

    @GET
    @Path("{codigo: -?[0-9]+}/amortizacion")
    public RespuestaDto amortizacion(@PathParam("codigo") int codigo) {
        return RespuestaDto.ok(Mapeador.credito(servicio.consultar(codigo)));
    }

    @PUT
    @Path("{codigo: -?[0-9]+}/anular")
    public RespuestaDto anular(@PathParam("codigo") int codigo) {
        return RespuestaDto.ok(Mapeador.credito(servicio.anular(codigo)), "Crédito anulado");
    }
}
