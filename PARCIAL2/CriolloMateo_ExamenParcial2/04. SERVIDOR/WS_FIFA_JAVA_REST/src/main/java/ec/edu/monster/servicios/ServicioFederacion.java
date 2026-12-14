package ec.edu.monster.servicios;

import ec.edu.monster.datos.AsientoDao;
import ec.edu.monster.datos.ConexionBD;
import ec.edu.monster.datos.LocalidadDao;
import ec.edu.monster.datos.PartidoDao;
import ec.edu.monster.modelo.Asiento;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Decremento;
import ec.edu.monster.modelo.Localidad;
import ec.edu.monster.modelo.Partido;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Servicios 3, 4 y 5 de la Federación: partidos disponibles, localidades con
 * disponibilidad y decremento de la disponibilidad al vender.
 *
 * @author Mateo Criollo
 */
@ApplicationScoped
public class ServicioFederacion {

    private final ConexionBD bd = ConexionBD.getInstancia();

    @Inject
    private PartidoDao partidoDao;
    @Inject
    private LocalidadDao localidadDao;
    @Inject
    private AsientoDao asientoDao;

    /** Vacía = hoy. Los partidos son de jun-jul 2026: en la demo se fija una fecha anterior. */
    @Inject
    @ConfigProperty(name = "fifa.fechaReferencia")
    private Optional<LocalDate> fechaReferencia;

    /**
     * Servicio 3: partidos con FECHA mayor o igual que la fecha actual (o la de referencia).
     */
    public List<Partido> partidosDisponibles() throws ExcepcionServicio {
        LocalDateTime desde = fechaReferencia.map(LocalDate::atStartOfDay).orElseGet(LocalDateTime::now);
        return bd.transaccion(cn -> partidoDao.desde(cn, desde));
    }

    /**
     * Servicio 4: localidades del partido con DISPONIBILIDAD mayor a cero.
     */
    public List<Localidad> localidades(String partido) throws ExcepcionServicio {
        String codigo = ServicioValidacion.codigo(partido, "código de partido");
        return bd.transaccion(cn -> {
            partidoExistente(cn, codigo);
            return localidadDao.conDisponibilidad(cn, codigo);
        });
    }

    /**
     * Estado de cada asiento del partido, para el mapa del estadio.
     */
    public List<Asiento> asientos(String partido) throws ExcepcionServicio {
        String codigo = ServicioValidacion.codigo(partido, "código de partido");
        return bd.transaccion(cn -> {
            partidoExistente(cn, codigo);
            return asientoDao.dePartido(cn, codigo);
        });
    }

    /**
     * Servicio 5: vende los asientos y resta su número a la DISPONIBILIDAD, en
     * una sola transacción. La localidad se bloquea primero, así dos ventas
     * simultáneas no pueden dejarla negativa ni vender el mismo asiento.
     */
    public Decremento decrementar(String localidad, Integer cantidad, List<String> asientos)
            throws ExcepcionServicio {
        String codigo = ServicioValidacion.codigo(localidad, "código de localidad");
        List<String> vendidos = ServicioValidacion.asientos(cantidad, asientos);
        return bd.transaccion(cn -> {
            OptionalInt disponibilidad = localidadDao.bloquearDisponibilidad(cn, codigo);
            if (disponibilidad.isEmpty()) {
                throw new ExcepcionServicio(CodigoError.LOC_001);
            }
            List<String> estados = asientoDao.bloquearEstados(cn, codigo, vendidos);
            if (estados.size() != vendidos.size()) {
                throw new ExcepcionServicio(CodigoError.ASI_001);
            }
            if (estados.stream().anyMatch(estado -> !"LIBRE".equals(estado))) {
                throw new ExcepcionServicio(CodigoError.ASI_002);
            }
            if (disponibilidad.getAsInt() < vendidos.size()) {
                throw new ExcepcionServicio(CodigoError.LOC_002);
            }
            asientoDao.marcarVendidos(cn, vendidos);
            localidadDao.decrementar(cn, codigo, vendidos.size());
            return new Decremento(codigo, vendidos.size(), disponibilidad.getAsInt() - vendidos.size(), vendidos);
        });
    }

    private void partidoExistente(Connection cn, String codigo) throws SQLException, ExcepcionServicio {
        if (!partidoDao.existe(cn, codigo)) {
            throw new ExcepcionServicio(CodigoError.PAR_001);
        }
    }
}
