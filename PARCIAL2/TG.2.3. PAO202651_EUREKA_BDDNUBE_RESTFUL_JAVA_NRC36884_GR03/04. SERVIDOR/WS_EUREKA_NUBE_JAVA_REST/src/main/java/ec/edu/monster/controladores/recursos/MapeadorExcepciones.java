package ec.edu.monster.controladores.recursos;

import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.servicios.ExcepcionServicio.ErrorServicio;
import jakarta.json.bind.JsonbException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Convierte toda falla en una respuesta JSON con ErrorServicio (RNF-009):
 * sesión y credenciales 401, rol no autorizado (AUTH-005) 403, cuenta, agencia
 * o QR inexistente 404, servicio externo caído (EXT) 503, base de datos
 * (SYS-001) 500 y los demás errores de datos o de negocio 400.
 *
 * @author carlo
 */
@Provider
public class MapeadorExcepciones implements ExceptionMapper<Throwable> {

    private static final Logger LOG = Logger.getLogger(MapeadorExcepciones.class.getName());

    @Override
    public Response toResponse(Throwable error) {
        if (error instanceof ExcepcionServicio negocio) {
            return respuesta(negocio);
        }
        // JSON mal formado o un valor que no es número en "importe"
        if (causadoPorJson(error) || (error instanceof WebApplicationException web
                && web.getResponse().getStatus() == Response.Status.BAD_REQUEST.getStatusCode())) {
            return respuesta(new ExcepcionServicio(CodigoError.DATA_001));
        }
        // Ruta inexistente, método no permitido, etc.: también estructurado
        if (error instanceof WebApplicationException web) {
            Response.StatusType estado = web.getResponse().getStatusInfo();
            return construir(estado.getStatusCode(),
                    new ErrorServicio("HTTP-" + estado.getStatusCode(), estado.getReasonPhrase()));
        }
        LOG.log(Level.SEVERE, "Error no controlado", error);
        return respuesta(new ExcepcionServicio(CodigoError.SYS_001));
    }

    /**
     * Respuesta de una ExcepcionServicio; la usa también ManejadorAutenticacion.
     */
    public static Response respuesta(ExcepcionServicio error) {
        return construir(estadoHttp(error.getCodigoError()).getStatusCode(), error.getFaultInfo());
    }

    /**
     * Código HTTP de cada error de negocio (sección 4.2 del README del grupo). Una cuenta ajena
     * responde 404 igual que una inexistente, para no revelar qué cuentas existen.
     */
    public static Response.Status estadoHttp(CodigoError codigo) {
        return switch (codigo) {
            case AUTH_005 -> Response.Status.FORBIDDEN;
            case CTA_001, AGE_001, QR_001 -> Response.Status.NOT_FOUND;
            case EXT_001, EXT_002 -> Response.Status.SERVICE_UNAVAILABLE;
            case SYS_001 -> Response.Status.INTERNAL_SERVER_ERROR;
            default -> codigo.getCodigo().startsWith("AUTH")
                    ? Response.Status.UNAUTHORIZED : Response.Status.BAD_REQUEST;
        };
    }

    private static Response construir(int estado, ErrorServicio cuerpo) {
        return Response.status(estado).type(MediaType.APPLICATION_JSON).entity(cuerpo).build();
    }

    private static boolean causadoPorJson(Throwable error) {
        for (Throwable causa = error; causa != null; causa = causa.getCause()) {
            if (causa instanceof JsonbException) {
                return true;
            }
        }
        return false;
    }
}
