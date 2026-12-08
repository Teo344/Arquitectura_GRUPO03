package ec.edu.monster.controladores.recursos;

import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.servicios.ServicioComercio;
import ec.edu.monster.servicios.ServicioPagoQR;
import ec.edu.monster.vista.RespuestaDto;
import ec.edu.monster.vista.RespuestaMapeador;
import ec.edu.monster.vista.SolicitudEstadoQRDto;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

/**
 * Comercios, sus códigos QR y sus cobros. /comercios y /qr (RF-13 y RF-14) son solo del CAJERO
 * (AUTH-005, 403, para el cliente). /cobros (RF-19) es de los dos roles: el cajero ve todos los
 * comercios y el cliente, los comercios cuya cuenta receptora es suya. Va en la raíz de /api
 * porque sirve tres colecciones.
 *
 * @author carlo
 */
@Path("")
@Protegido
@Produces(MediaType.APPLICATION_JSON)
public class ComercioRecurso {

    @Inject
    private ServicioComercio servicioComercio;

    @Inject
    private ServicioPagoQR servicioPagoQR;

    @Inject
    private RespuestaMapeador mapeador;

    @Context
    private HttpServletRequest peticion;

    @GET
    @Path("comercios")
    public RespuestaDto listarEstablecimientos() throws ExcepcionServicio {
        return mapeador.deEstablecimientos(servicioComercio.listarEstablecimientos(Parametros.sesion(peticion)));
    }

    @POST
    @Path("comercios/{id}/qr")
    public RespuestaDto generarQR(@PathParam("id") String idEstablecimiento) throws ExcepcionServicio {
        return mapeador.deQR(servicioComercio.generarQR(Parametros.sesion(peticion),
                Parametros.entero(idEstablecimiento)), "Código QR generado");
    }

    /** Cuerpo {"estado": "ACTIVO" | "INACTIVO"}. */
    @PUT
    @Path("qr/{idQr}/estado")
    @Consumes(MediaType.APPLICATION_JSON)
    public RespuestaDto cambiarEstadoQR(@PathParam("idQr") String idQr, SolicitudEstadoQRDto solicitud)
            throws ExcepcionServicio {
        String estado = solicitud != null ? solicitud.estado : null;
        return mapeador.deQR(servicioComercio.cambiarEstadoQR(Parametros.sesion(peticion), Parametros.entero(idQr),
                estado), "Estado del código QR actualizado");
    }

    /** imagenQR: PNG de 300x300 en base64 (solo de un QR activo). */
    @GET
    @Path("qr/{idQr}/imagen")
    public RespuestaDto obtenerImagenQR(@PathParam("idQr") String idQr) throws ExcepcionServicio {
        return mapeador.deImagenQR(servicioComercio.obtenerImagenQR(Parametros.sesion(peticion),
                Parametros.entero(idQr)));
    }

    @GET
    @Path("cobros")
    public RespuestaDto cobrosRecibidos() throws ExcepcionServicio {
        return mapeador.deCobros(servicioPagoQR.cobrosRecibidos(Parametros.sesion(peticion)));
    }
}
