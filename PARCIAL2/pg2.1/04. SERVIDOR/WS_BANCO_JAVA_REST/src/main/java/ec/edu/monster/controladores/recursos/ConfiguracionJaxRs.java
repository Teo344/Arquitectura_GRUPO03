package ec.edu.monster.controladores.recursos;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import java.util.Map;

/**
 * Activa JAX-RS: todos los recursos quedan bajo /api. {@link ProveedorJson} es el único que lee y
 * escribe JSON: sin indicarlo aquí, Jersey registra además JSON-B y en algunos despliegues lo elige.
 *
 * @author carlo
 */
@ApplicationPath("api")
public class ConfiguracionJaxRs extends Application {

    @Override
    public Map<String, Object> getProperties() {
        return Map.of("jersey.config.jsonFeature", ProveedorJson.class.getSimpleName());
    }
}
