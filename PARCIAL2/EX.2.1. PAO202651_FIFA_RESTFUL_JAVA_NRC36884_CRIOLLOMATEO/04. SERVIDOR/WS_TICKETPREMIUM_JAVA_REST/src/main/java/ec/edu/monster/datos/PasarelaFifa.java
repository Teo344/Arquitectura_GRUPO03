package ec.edu.monster.datos;

import ec.edu.monster.modelo.LocalidadFifa;
import ec.edu.monster.modelo.PartidoFifa;
import ec.edu.monster.servicios.ExcepcionServicio;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Map;

/**
 * Los servicios de la Federación (WS_FIFA_JAVA_REST): es el "DAO" remoto de
 * partidos y localidades; TicketPremium no ve la base fifadb.
 *
 * @author Mateo Criollo
 */
@ApplicationScoped
public class PasarelaFifa {

    private final ClienteRest fifa = new ClienteRest("La Federación", "fifa");

    /** Servicio 3: partidos con fecha mayor o igual a la actual. */
    public List<PartidoFifa> partidosDisponibles() throws ExcepcionServicio {
        return List.of(fifa.get("partidos", PartidoFifa[].class));
    }

    /** Servicio 4: localidades con disponibilidad y precio. */
    public List<LocalidadFifa> localidades(String partido) throws ExcepcionServicio {
        return List.of(fifa.get("partidos/" + ClienteRest.codificar(partido) + "/localidades", LocalidadFifa[].class));
    }

    /** Servicio 5: vende los asientos y decrementa la disponibilidad de su localidad. */
    public void decrementar(String localidad, List<String> asientos) throws ExcepcionServicio {
        fifa.post("localidades/" + ClienteRest.codificar(localidad) + "/decrementos",
                Map.of("cantidad", asientos.size(), "asientos", asientos), Object.class);
    }
}
