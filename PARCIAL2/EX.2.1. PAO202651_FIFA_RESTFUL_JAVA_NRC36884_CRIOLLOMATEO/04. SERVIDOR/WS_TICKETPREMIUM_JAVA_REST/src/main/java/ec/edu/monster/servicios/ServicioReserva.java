package ec.edu.monster.servicios;

import ec.edu.monster.datos.AsientoDao;
import ec.edu.monster.datos.ConexionBD;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Reserva;
import ec.edu.monster.seguridad.Sesion;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Carrito: reserva temporal de asientos. Una reserva vale reserva.minutos
 * (10); después el asiento vuelve a quedar libre.
 *
 * @author Mateo Criollo
 */
@ApplicationScoped
public class ServicioReserva {

    /** Lo máximo que un cliente reserva o compra de una vez. */
    public static final int MAXIMO_ASIENTOS = 20;

    private final ConexionBD bd = ConexionBD.getInstancia();

    @Inject
    private AsientoDao asientoDao;

    @Inject
    @ConfigProperty(name = "reserva.minutos")
    private int minutos;

    public int minutos() {
        return minutos;
    }

    /**
     * Reserva asientos libres o renueva los que ya son del cliente. Si alguno
     * lo tiene otro cliente o ya se vendió, no se reserva ninguno (ASI-002).
     */
    public List<Reserva> reservar(Sesion sesion, List<String> asientos) throws ExcepcionServicio {
        List<String> codigos = asientos(asientos);
        return bd.transaccion(cn -> {
            asientoDao.liberarVencidas(cn, minutos);
            List<AsientoDao.Bloqueado> bloqueados = asientoDao.bloquear(cn, codigos);
            if (bloqueados.size() != codigos.size()) {
                throw new ExcepcionServicio(CodigoError.ASI_001);
            }
            for (AsientoDao.Bloqueado a : bloqueados) {
                boolean propio = "RESERVADO".equals(a.estado()) && sesion.cedula().equals(a.reservadoPor());
                if (!"LIBRE".equals(a.estado()) && !propio) {
                    throw new ExcepcionServicio(CodigoError.ASI_002, "El asiento " + a.codigo() + " no está disponible");
                }
            }
            asientoDao.reservar(cn, codigos, sesion.cedula());
            return asientoDao.reservasDe(cn, sesion.cedula(), minutos);
        });
    }

    public List<Reserva> misReservas(Sesion sesion) throws ExcepcionServicio {
        return bd.transaccion(cn -> {
            asientoDao.liberarVencidas(cn, minutos);
            return asientoDao.reservasDe(cn, sesion.cedula(), minutos);
        });
    }

    public void liberar(Sesion sesion, String asiento) throws ExcepcionServicio {
        String codigo = ServicioValidacion.codigo(asiento, "código de asiento", 30);
        bd.transaccion(cn -> {
            if (asientoDao.liberar(cn, List.of(codigo), sesion.cedula()) == 0) {
                throw new ExcepcionServicio(CodigoError.ASI_003);
            }
            return null;
        });
    }

    /**
     * Entre 1 y MAXIMO_ASIENTOS códigos válidos, sin repetir.
     */
    public static List<String> asientos(List<String> asientos) throws ExcepcionServicio {
        if (asientos == null || asientos.isEmpty() || asientos.size() > MAXIMO_ASIENTOS) {
            throw new ExcepcionServicio(CodigoError.DATA_001, "Indique entre 1 y " + MAXIMO_ASIENTOS + " asientos");
        }
        Set<String> unicos = new LinkedHashSet<>();
        for (String asiento : asientos) {
            if (!unicos.add(ServicioValidacion.codigo(asiento, "código de asiento", 30))) {
                throw new ExcepcionServicio(CodigoError.DATA_001, "El asiento " + asiento.trim() + " está repetido");
            }
        }
        return new ArrayList<>(unicos);
    }
}
