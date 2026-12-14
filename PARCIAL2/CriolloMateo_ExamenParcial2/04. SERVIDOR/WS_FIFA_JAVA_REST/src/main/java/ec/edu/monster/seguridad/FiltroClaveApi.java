package ec.edu.monster.seguridad;

import ec.edu.monster.controladores.recursos.MapeadorExcepciones;
import ec.edu.monster.datos.ConexionBD;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.servicios.ExcepcionServicio;
import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.ext.Provider;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.logging.Logger;

/**
 * Autenticación entre sistemas: todo recurso de la Federación exige la cabecera
 * X-Api-Key (api.clave de db.properties). Solo TicketPremium la conoce; sin
 * clave configurada se rechaza todo.
 *
 * @author Mateo Criollo
 */
@Provider
@Priority(Priorities.AUTHENTICATION)
public class FiltroClaveApi implements ContainerRequestFilter {

    private static final Logger LOG = Logger.getLogger(FiltroClaveApi.class.getName());
    public static final String CABECERA = "X-Api-Key";

    private final byte[] claveEsperada;

    public FiltroClaveApi() {
        String clave = ConexionBD.getInstancia().propiedad("api.clave");
        if (clave.isEmpty()) {
            LOG.severe("api.clave no está configurada: la Federación rechazará todas las peticiones");
        }
        claveEsperada = clave.isEmpty() ? null : clave.getBytes(StandardCharsets.UTF_8);
    }

    /**
     * MessageDigest.isEqual compara en tiempo constante.
     */
    @Override
    public void filter(ContainerRequestContext contexto) {
        String recibida = contexto.getHeaderString(CABECERA);
        boolean valida = claveEsperada != null && recibida != null
                && MessageDigest.isEqual(claveEsperada, recibida.getBytes(StandardCharsets.UTF_8));
        if (!valida) {
            contexto.abortWith(MapeadorExcepciones.respuesta(new ExcepcionServicio(CodigoError.AUTH_004),
                    "/" + contexto.getUriInfo().getPath()));
        }
    }
}
