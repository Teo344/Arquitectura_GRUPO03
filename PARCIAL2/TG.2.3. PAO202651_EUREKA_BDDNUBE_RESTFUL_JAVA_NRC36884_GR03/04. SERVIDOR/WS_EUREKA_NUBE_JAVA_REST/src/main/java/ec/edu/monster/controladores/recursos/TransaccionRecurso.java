package ec.edu.monster.controladores.recursos;

import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.servicios.ServicioTransaccion;
import ec.edu.monster.vista.RespuestaDto;
import ec.edu.monster.vista.RespuestaMapeador;
import ec.edu.monster.vista.SolicitudTransaccionDto;
import ec.edu.monster.vista.SolicitudTransferenciaDto;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

/**
 * Depósito (RF-05) y retiro (RF-06), solo el CAJERO; transferencia (RF-07), los dos roles (el
 * cliente, desde una cuenta propia). El empleado de cada movimiento sale de la sesión (9999 si es
 * un cliente), nunca del cuerpo de la petición.
 *
 * @author carlo
 */
@Path("transacciones")
@Protegido
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class TransaccionRecurso {

    @Inject
    private ServicioTransaccion servicioTransaccion;

    @Inject
    private RespuestaMapeador mapeador;

    @Context
    private HttpServletRequest peticion;

    @POST
    @Path("depositos")
    public RespuestaDto depositar(SolicitudTransaccionDto solicitud) throws ExcepcionServicio {
        SolicitudTransaccionDto s = solicitud != null ? solicitud : new SolicitudTransaccionDto();
        return mapeador.deDeposito(servicioTransaccion.depositar(Parametros.sesion(peticion), s.cuenta, s.importe));
    }

    @POST
    @Path("retiros")
    public RespuestaDto retirar(SolicitudTransaccionDto solicitud) throws ExcepcionServicio {
        SolicitudTransaccionDto s = solicitud != null ? solicitud : new SolicitudTransaccionDto();
        return mapeador.deRetiro(servicioTransaccion.retirar(Parametros.sesion(peticion), s.cuenta, s.importe));
    }

    @POST
    @Path("transferencias")
    public RespuestaDto transferir(SolicitudTransferenciaDto solicitud) throws ExcepcionServicio {
        SolicitudTransferenciaDto s = solicitud != null ? solicitud : new SolicitudTransferenciaDto();
        return mapeador.deTransferencia(servicioTransaccion.transferir(Parametros.sesion(peticion),
                s.cuentaOrigen, s.cuentaDestino, s.importe));
    }
}
