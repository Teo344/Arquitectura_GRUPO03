package ec.edu.monster.integracion;

import com.google.gson.reflect.TypeToken;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.servicios.ExcepcionServicio;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * La Federación (WS_FIFA_JAVA_REST): partidos, localidades y su disponibilidad.
 *
 * @author carlo
 */
@ApplicationScoped
public class ClienteFifaRest extends ClienteRest {

    private static final Type PARTIDOS = new TypeToken<List<DatosFifa.Partido>>() { }.getType();
    private static final Type LOCALIDADES = new TypeToken<List<DatosFifa.Localidad>>() { }.getType();

    @Inject
    @ConfigProperty(name = "integracion.url-fifa")
    String url;

    public ClienteFifaRest() {
        super("FIFA", "fifa.clave-api", CodigoError.INT_001);
    }

    @Override
    protected String url() {
        return url;
    }

    public List<DatosFifa.Partido> partidos() {
        return get("partidos", PARTIDOS);
    }

    public DatosFifa.Partido partido(String codigo) {
        return get("partidos/" + codigo, DatosFifa.Partido.class);
    }

    public List<DatosFifa.Localidad> localidades(String partido) {
        return get("partidos/" + partido + "/localidades", LOCALIDADES);
    }

    public DatosFifa.Localidad localidad(String codigo) {
        return get("localidades/" + codigo, DatosFifa.Localidad.class);
    }

    public void decrementar(String localidad, int cantidad, String referencia) {
        ejecutar("POST", "localidades/" + localidad + "/decrementar", Map.of("cantidad", cantidad, "referencia", referencia));
    }

    /** Compensación; si esa referencia nunca se decrementó (FIFA-005) no hay nada que hacer. */
    public void reintegrar(String localidad, int cantidad, String referencia) {
        try {
            ejecutar("POST", "localidades/" + localidad + "/reintegrar", Map.of("cantidad", cantidad, "referencia", referencia));
        } catch (ExcepcionServicio e) {
            if (!"FIFA-005".equals(e.getCodigo())) {
                throw e;
            }
        }
    }

    public void sincronizarPartido(Map<String, Object> partido) {
        ejecutar("POST", "partidos", partido);
    }

    public void eliminarPartido(String codigo) {
        ejecutar("DELETE", "partidos/" + codigo, null);
    }
}
