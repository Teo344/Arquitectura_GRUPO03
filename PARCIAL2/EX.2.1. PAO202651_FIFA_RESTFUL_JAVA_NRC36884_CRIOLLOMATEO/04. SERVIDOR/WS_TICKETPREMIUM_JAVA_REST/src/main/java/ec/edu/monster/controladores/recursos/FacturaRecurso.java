package ec.edu.monster.controladores.recursos;

import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Cotizacion;
import ec.edu.monster.modelo.CreditoBanco;
import ec.edu.monster.modelo.Factura;
import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.seguridad.Sesiones;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.servicios.GeneradorQr;
import ec.edu.monster.servicios.ServicioFacturacion;
import ec.edu.monster.vista.PagoQrDto;
import ec.edu.monster.vista.SolicitudFacturaDto;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.util.List;

/**
 * Facturas: cotización, compra (201 + Location), mis compras, pago con QR,
 * tabla de amortización e imagen QR.
 *
 * @author Mateo Criollo
 */
@Path("facturas")
@Protegido
@Produces(MediaType.APPLICATION_JSON)
public class FacturaRecurso {

    @Inject
    private ServicioFacturacion servicio;

    @Context
    private HttpServletRequest peticion;

    @Context
    private UriInfo uriInfo;

    @POST
    @Path("cotizacion")
    @Consumes(MediaType.APPLICATION_JSON)
    public Cotizacion cotizar(SolicitudFacturaDto solicitud) throws ExcepcionServicio {
        return servicio.cotizar(Sesiones.de(peticion), solicitud);
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response facturar(SolicitudFacturaDto solicitud) throws ExcepcionServicio {
        Factura factura = servicio.facturar(Sesiones.de(peticion), solicitud);
        return Response.created(uriInfo.getAbsolutePathBuilder().path(factura.numero()).build())
                .entity(factura).build();
    }

    @GET
    public List<Factura> listar() throws ExcepcionServicio {
        return servicio.listar(Sesiones.de(peticion));
    }

    @GET
    @Path("{numero}")
    public Factura factura(@PathParam("numero") String numero) throws ExcepcionServicio {
        return servicio.factura(Sesiones.de(peticion), numero);
    }

    @POST
    @Path("{numero}/pago-qr")
    @Consumes(MediaType.APPLICATION_JSON)
    public Factura pagarQr(@PathParam("numero") String numero, PagoQrDto pago) throws ExcepcionServicio {
        if (pago == null) {
            throw new ExcepcionServicio(CodigoError.DATA_001);
        }
        return servicio.pagarQr(Sesiones.de(peticion), numero, pago.cuenta);
    }

    @GET
    @Path("{numero}/amortizacion")
    public CreditoBanco amortizacion(@PathParam("numero") String numero) throws ExcepcionServicio {
        return servicio.amortizacion(Sesiones.de(peticion), numero);
    }

    /**
     * PNG: el QR de pago si la factura está pendiente, o el del boleto si ya se emitió.
     */
    @GET
    @Path("{numero}/qr")
    @Produces("image/png")
    public Response qr(@PathParam("numero") String numero) throws ExcepcionServicio {
        return Response.ok(GeneradorQr.png(servicio.textoQr(Sesiones.de(peticion), numero)), "image/png").build();
    }
}
