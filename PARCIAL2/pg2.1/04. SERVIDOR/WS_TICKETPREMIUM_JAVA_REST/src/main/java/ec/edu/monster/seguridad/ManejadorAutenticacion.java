package ec.edu.monster.seguridad;

import ec.edu.monster.controladores.recursos.MapeadorExcepciones;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.servicios.ExcepcionServicio;
import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ResourceInfo;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.ext.Provider;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Autenticación por token: lee "Authorization: Bearer &lt;token&gt;", lo valida con
 * {@link GestorToken}, revisa el rol de {@link Protegido} y deja la {@link Sesion} en la petición. Si
 * falla, corta la petición con AUTH-003 (401) o AUTH-005 (403).
 *
 * @author carlo
 */
@Provider
@Protegido
@Priority(Priorities.AUTHENTICATION)
public class ManejadorAutenticacion implements ContainerRequestFilter {

    /** Las propiedades de la petición JAX-RS son los atributos de la HttpServletRequest. */
    public static final String PROPIEDAD_SESION = "sesion";
    private static final String PREFIJO = "Bearer ";

    @Inject
    private GestorToken gestorToken;

    @Context
    private ResourceInfo recurso;

    @Override
    public void filter(ContainerRequestContext contexto) {
        try {
            Sesion sesion = gestorToken.validar(leerToken(contexto.getHeaderString(HttpHeaders.AUTHORIZATION)));
            List<String> roles = rolesPermitidos(recurso.getResourceMethod());
            if (!roles.isEmpty() && !roles.contains(sesion.rol())) {
                throw new ExcepcionServicio(CodigoError.AUTH_005);
            }
            contexto.setProperty(PROPIEDAD_SESION, sesion);
        } catch (ExcepcionServicio e) {
            contexto.abortWith(MapeadorExcepciones.respuesta(e));
        }
    }

    /** El token de una cabecera Authorization, o null si no hay. Lo usa también el cierre de sesión. */
    public static String leerToken(String cabecera) {
        return cabecera != null && cabecera.startsWith(PREFIJO) ? cabecera.substring(PREFIJO.length()) : null;
    }

    private static List<String> rolesPermitidos(Method metodo) {
        Protegido protegido = metodo.getAnnotation(Protegido.class);
        if (protegido == null) {
            protegido = metodo.getDeclaringClass().getAnnotation(Protegido.class);
        }
        return List.of(protegido.value());
    }
}
