package ec.edu.monster.service;

import ec.edu.monster.config.JpaUtil;
import ec.edu.monster.model.Agencia;
import ec.edu.monster.repository.AgenciaRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Reglas de negocio de las agencias. Dueña: Persona B.
 *
 * <ul>
 *   <li>Solo se entregan agencias ACTIVAS (MAP02, MAP04).</li>
 *   <li>Se excluyen las de coordenadas inválidas: latitud fuera de [-90, 90], longitud fuera
 *       de [-180, 180] o el punto (0, 0), que suele ser un dato sin completar. Cada exclusión
 *       queda en el log con el código de la agencia (MAP12).</li>
 * </ul>
 * Este servicio nunca recibe ni registra la ubicación del cliente: las rutas se calculan en el
 * navegador con OSRM.
 */
public class AgenciaService {

    private static final Logger LOG = Logger.getLogger(AgenciaService.class.getName());
    private static final BigDecimal LAT_MAX = BigDecimal.valueOf(90);
    private static final BigDecimal LON_MAX = BigDecimal.valueOf(180);

    private final AgenciaRepository repositorio = new AgenciaRepository();

    public List<Agencia> obtenerAgenciasDisponibles() {
        List<Agencia> activas = JpaUtil.consultar(repositorio::listarActivas);
        return activas.stream().filter(AgenciaService::coordenadasValidas).toList();
    }

    /** true si la agencia se puede ubicar en el mapa; si no, lo registra en el log. */
    static boolean coordenadasValidas(Agencia agencia) {
        String problema = problemaDeCoordenadas(agencia.getLatitud(), agencia.getLongitud());
        if (problema != null) {
            LOG.log(Level.WARNING, "Agencia {0} excluida del mapa: {1}", new Object[]{agencia.getCodigo(), problema});
            return false;
        }
        return true;
    }

    /** Motivo por el que las coordenadas no sirven, o null si son válidas. */
    public static String problemaDeCoordenadas(BigDecimal latitud, BigDecimal longitud) {
        if (latitud == null || longitud == null) {
            return "sin coordenadas";
        }
        if (latitud.abs().compareTo(LAT_MAX) > 0) {
            return "latitud fuera de rango [-90, 90]";
        }
        if (longitud.abs().compareTo(LON_MAX) > 0) {
            return "longitud fuera de rango [-180, 180]";
        }
        if (latitud.signum() == 0 && longitud.signum() == 0) {
            return "coordenadas (0, 0) sin completar";
        }
        return null;
    }
}
