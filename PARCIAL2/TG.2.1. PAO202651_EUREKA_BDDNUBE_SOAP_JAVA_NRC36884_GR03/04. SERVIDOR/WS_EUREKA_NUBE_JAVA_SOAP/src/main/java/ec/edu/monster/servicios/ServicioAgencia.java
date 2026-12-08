package ec.edu.monster.servicios;

import ec.edu.monster.datos.AgenciaDao;
import ec.edu.monster.integracion.OsrmClient;
import ec.edu.monster.integracion.ProveedorRutas;
import ec.edu.monster.modelo.Agencia;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Rol;
import ec.edu.monster.modelo.Ruta;
import ec.edu.monster.seguridad.ServicioAutorizacion;
import ec.edu.monster.seguridad.Sesion;
import jakarta.enterprise.context.ApplicationScoped;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Agencias activas (RF-11) y ruta desde el cliente hasta una agencia (RF-12). La ruta la calcula
 * el SERVIDOR con OSRM (mashup en el servidor): cualquier cliente, incluida la consola, recibe
 * las alternativas, la más rápida, la más corta y los pasos.
 * <ul>
 *   <li>Solo agencias ACTIVAS (MAP02, MAP04).</li>
 *   <li>Una agencia con coordenadas inválidas (fuera de rango o (0,0)) se excluye y se registra en
 *       el log (MAP12). Nunca se registran las coordenadas del cliente.</li>
 *   <li>AGE-001: la agencia no existe, no está activa o no tiene coordenadas válidas.</li>
 *   <li>EXT-002: OSRM no responde; las agencias siguen disponibles.</li>
 * </ul>
 *
 * @author carlo
 */
@ApplicationScoped
public class ServicioAgencia {

    private static final Logger LOG = Logger.getLogger(ServicioAgencia.class.getName());

    private final AgenciaDao agenciaDao;
    private final ProveedorRutas rutas;
    private final ServicioAutorizacion autorizacion;

    public ServicioAgencia() {
        this(new OsrmClient());
    }

    /** Para pruebas: otro proveedor de rutas (por ejemplo uno caído). */
    public ServicioAgencia(ProveedorRutas rutas) {
        this.agenciaDao = new AgenciaDao();
        this.rutas = rutas;
        this.autorizacion = new ServicioAutorizacion();
    }

    public List<Agencia> listarAgencias(Sesion sesion) throws ExcepcionServicio {
        autorizacion.exigir(sesion, Rol.CAJERO, Rol.CLIENTE);
        List<Agencia> validas = new ArrayList<>();
        for (Agencia agencia : Transacciones.consultar(agenciaDao::listarActivas)) {
            String problema = problemaDeCoordenadas(agencia.latitud(), agencia.longitud());
            if (problema == null) {
                validas.add(agencia);
            } else {
                LOG.log(Level.WARNING, "Agencia {0} excluida: {1}", new Object[]{agencia.codigo(), problema});
            }
        }
        return validas;
    }

    public Ruta calcularRuta(Sesion sesion, String codigoAgencia, BigDecimal latitud, BigDecimal longitud)
            throws ExcepcionServicio {
        autorizacion.exigir(sesion, Rol.CAJERO, Rol.CLIENTE);
        if (codigoAgencia == null || codigoAgencia.isBlank() || problemaDeCoordenadas(latitud, longitud) != null) {
            throw new ExcepcionServicio(CodigoError.DATA_001);
        }
        Agencia agencia = Transacciones.consultar(cn -> agenciaDao.buscar(cn, codigoAgencia.trim().toUpperCase()))
                .filter(a -> AgenciaDao.ACTIVA.equals(a.estado()))
                .filter(a -> problemaDeCoordenadas(a.latitud(), a.longitud()) == null)
                .orElseThrow(() -> new ExcepcionServicio(CodigoError.AGE_001));
        List<Ruta.Alternativa> alternativas = rutas.calcular(latitud.doubleValue(), longitud.doubleValue(),
                agencia.latitud().doubleValue(), agencia.longitud().doubleValue());
        int masRapida = 0;
        int masCorta = 0;
        for (int i = 1; i < alternativas.size(); i++) {
            if (alternativas.get(i).duracionSegundos() < alternativas.get(masRapida).duracionSegundos()) {
                masRapida = i;
            }
            if (alternativas.get(i).distanciaMetros() < alternativas.get(masCorta).distanciaMetros()) {
                masCorta = i;
            }
        }
        return new Ruta(agencia, latitud, longitud, alternativas, masRapida, masCorta, rutas.nombre());
    }

    /** null si las coordenadas sirven; si no, el motivo (para el log). */
    public static String problemaDeCoordenadas(BigDecimal latitud, BigDecimal longitud) {
        if (latitud == null || longitud == null) {
            return "sin coordenadas";
        }
        if (latitud.abs().compareTo(BigDecimal.valueOf(90)) > 0) {
            return "latitud fuera de [-90, 90]";
        }
        if (longitud.abs().compareTo(BigDecimal.valueOf(180)) > 0) {
            return "longitud fuera de [-180, 180]";
        }
        if (latitud.signum() == 0 && longitud.signum() == 0) {
            return "coordenadas (0, 0) sin completar";
        }
        return null;
    }
}
