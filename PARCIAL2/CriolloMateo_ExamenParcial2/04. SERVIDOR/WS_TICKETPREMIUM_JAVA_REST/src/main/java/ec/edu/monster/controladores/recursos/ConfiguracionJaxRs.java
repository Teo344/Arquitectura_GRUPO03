package ec.edu.monster.controladores.recursos;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Activa JAX-RS: todos los recursos quedan bajo /api/v1.
 *
 * @author Mateo Criollo
 */
@ApplicationPath("api/v1")
public class ConfiguracionJaxRs extends Application {
}
