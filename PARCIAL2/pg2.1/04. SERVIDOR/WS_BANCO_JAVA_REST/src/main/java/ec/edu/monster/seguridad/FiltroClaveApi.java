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

/**
 * Autenticación entre sistemas: solo TicketPremium conoce la clave (api.clave de db.properties) y la
 * envía en la cabecera X-Clave-Api. Protege todos los recursos. Sin clave configurada el servicio no
 * atiende (SYS-001).
 *
 * @author carlo
 */
@Provider
@Priority(Priorities.AUTHENTICATION)
public class FiltroClaveApi implements ContainerRequestFilter {

    public static final String CABECERA = "X-Clave-Api";

    /** MessageDigest.isEqual compara en tiempo constante: el tiempo no revela qué caracteres coinciden. */
    @Override
    public void filter(ContainerRequestContext contexto) {
        String clave = ConexionBD.getInstancia().propiedad("api.clave");
        if (clave == null) {
            contexto.abortWith(MapeadorExcepciones.respuesta(new ExcepcionServicio(CodigoError.SYS_001)));
            return;
        }
        String recibida = contexto.getHeaderString(CABECERA);
        if (recibida == null || !MessageDigest.isEqual(clave.getBytes(StandardCharsets.UTF_8),
                recibida.getBytes(StandardCharsets.UTF_8))) {
            contexto.abortWith(MapeadorExcepciones.respuesta(new ExcepcionServicio(CodigoError.API_001)));
        }
    }
}
