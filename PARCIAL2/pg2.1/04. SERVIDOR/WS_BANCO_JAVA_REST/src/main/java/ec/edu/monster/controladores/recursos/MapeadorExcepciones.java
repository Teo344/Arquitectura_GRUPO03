package ec.edu.monster.controladores.recursos;

import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.servicios.ExcepcionServicio.ErrorServicio;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Convierte toda falla en una respuesta JSON con ErrorServicio y el código HTTP de su CodigoError.
 * Una ruta inexistente o un método no permitido también responden estructurados (HTTP-404,
 * HTTP-405...) y una excepción no controlada es SYS-001 (500), sin detalles internos.
 *
 * @author carlo
 */
@Provider
public class MapeadorExcepciones implements ExceptionMapper<Throwable> {

    private static final Logger LOG = Logger.getLogger(MapeadorExcepciones.class.getName());

    @Override
    public Response toResponse(Throwable error) {
        for (Throwable causa = error; causa != null; causa = causa.getCause()) {
            if (causa instanceof ExcepcionServicio negocio) {
                return respuesta(negocio);
            }
        }
        if (error instanceof WebApplicationException web) {
            Response.StatusType estado = web.getResponse().getStatusInfo();
            if (estado.getStatusCode() == Response.Status.BAD_REQUEST.getStatusCode()) {
                return respuesta(new ExcepcionServicio(CodigoError.DATA_001));
            }
            return construir(estado.getStatusCode(),
                    new ErrorServicio("HTTP-" + estado.getStatusCode(), mensaje(estado), null));
        }
        LOG.log(Level.SEVERE, "Error no controlado", error);
        return respuesta(new ExcepcionServicio(CodigoError.SYS_001));
    }

    /** Respuesta de una ExcepcionServicio; la usan también los filtros de seguridad. */
    public static Response respuesta(ExcepcionServicio error) {
        return construir(error.getEstadoHttp(), error.getErrorServicio());
    }

    private static String mensaje(Response.StatusType estado) {
        return switch (estado.getStatusCode()) {
            case 404 -> "El recurso no existe";
            case 405 -> "Método HTTP no permitido en este recurso";
            case 415 -> "El cuerpo debe enviarse como application/json";
            default -> estado.getReasonPhrase();
        };
    }

    private static Response construir(int estado, ErrorServicio cuerpo) {
        return Response.status(estado).type(MediaType.APPLICATION_JSON).entity(cuerpo).build();
    }
}
