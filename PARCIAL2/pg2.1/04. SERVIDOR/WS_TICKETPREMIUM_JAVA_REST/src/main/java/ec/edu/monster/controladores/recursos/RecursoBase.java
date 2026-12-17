package ec.edu.monster.controladores.recursos;

import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.seguridad.ManejadorAutenticacion;
import ec.edu.monster.seguridad.Sesion;
import ec.edu.monster.servicios.ExcepcionServicio;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.NotSupportedException;
import jakarta.ws.rs.core.Context;
import java.util.concurrent.CompletionStage;
import java.util.function.Function;

/**
 * Lo común de los recursos: la sesión de la petición, el cuerpo obligatorio y la atención aparte.
 *
 * @author carlo
 */
public abstract class RecursoBase {

    @Context
    private HttpServletRequest peticion;

    @Inject
    private EjecutorPeticiones ejecutor;

    /** La sesión que dejó ManejadorAutenticacion. */
    protected Sesion sesion() {
        return (Sesion) peticion.getAttribute(ManejadorAutenticacion.PROPIEDAD_SESION);
    }

    /** El cuerpo JSON es obligatorio: vacío responde DATA-001 (o HTTP-415 si ni siquiera se indicó su tipo). */
    protected <T> T cuerpo(T solicitud) {
        if (solicitud == null) {
            throw peticion.getContentType() == null ? new NotSupportedException() : new ExcepcionServicio(CodigoError.DATA_001);
        }
        return solicitud;
    }

    /** Atiende la petición fuera de los hilos HTTP (ver EjecutorPeticiones). */
    protected <T> CompletionStage<T> aparte(Function<Sesion, T> trabajo) {
        Sesion sesion = sesion();
        return ejecutor.ejecutar(() -> trabajo.apply(sesion));
    }
}
