package ec.edu.monster.servicios;

import ec.edu.monster.datos.AsientoDao;
import ec.edu.monster.datos.ConexionBD;
import ec.edu.monster.datos.EstadioDao;
import ec.edu.monster.datos.FacturaDao;
import ec.edu.monster.datos.PartidoDao;
import ec.edu.monster.datos.PasarelaFifa;
import ec.edu.monster.modelo.AsientoMapa;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Estadio;
import ec.edu.monster.modelo.LocalidadFifa;
import ec.edu.monster.modelo.MapaEstadio;
import ec.edu.monster.modelo.Partido;
import ec.edu.monster.modelo.PartidoDisponible;
import ec.edu.monster.modelo.PartidoFifa;
import ec.edu.monster.modelo.ReporteVentas;
import ec.edu.monster.seguridad.Sesion;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Funcionalidades 1, 2 y 4 de TicketPremium (partidos y localidades de la
 * Federación, reporte de ventas) y la plantilla del estadio.
 *
 * @author Mateo Criollo
 */
@ApplicationScoped
public class ServicioPartidos {

    private final ConexionBD bd = ConexionBD.getInstancia();

    @Inject
    private PasarelaFifa fifa;
    @Inject
    private PartidoDao partidoDao;
    @Inject
    private EstadioDao estadioDao;
    @Inject
    private AsientoDao asientoDao;
    @Inject
    private FacturaDao facturaDao;
    @Inject
    private ServicioReserva reservas;

    /**
     * Funcionalidad 1: los partidos disponibles que da la Federación, con el
     * nombre del estadio.
     */
    public List<PartidoDisponible> disponibles() throws ExcepcionServicio {
        List<PartidoFifa> partidos = fifa.partidosDisponibles();
        Map<String, Estadio> estadios = bd.transaccion(estadioDao::listar).stream()
                .collect(Collectors.toMap(Estadio::codigo, Function.identity()));
        List<PartidoDisponible> lista = new ArrayList<>();
        for (PartidoFifa p : partidos) {
            Estadio e = estadios.get(p.estadioCodigo());
            lista.add(new PartidoDisponible(p.codigo(), p.equipoLocal(), p.equipoVisitante(), p.fechaHora(),
                    p.estadioCodigo(), e == null ? null : e.nombre(), e == null ? null : e.ciudad(),
                    e == null ? null : e.paisCodigo()));
        }
        return lista;
    }

    /**
     * Funcionalidad 2: localidades con disponibilidad y precio del partido.
     */
    public List<LocalidadFifa> localidades(String partido) throws ExcepcionServicio {
        return fifa.localidades(ServicioValidacion.codigo(partido, "código de partido", 10));
    }

    /**
     * Plantilla del estadio: cada asiento LIBRE, RESERVADO o VENDIDO; al ADMIN
     * además le dice en qué factura, a qué cliente y quién se sienta.
     */
    public MapaEstadio mapa(Sesion sesion, String partido) throws ExcepcionServicio {
        String codigo = ServicioValidacion.codigo(partido, "código de partido", 10);
        return bd.transaccion(cn -> {
            Partido p = partido(cn, codigo);
            Estadio e = estadioDao.buscar(cn, p.estadioCodigo()).orElseThrow();
            asientoDao.liberarVencidas(cn, reservas.minutos());
            List<AsientoMapa> asientos = asientoDao.mapa(cn, codigo, sesion.cedula(), sesion.esAdmin());
            return new MapaEstadio(codigo, p.equipoLocal() + " vs " + p.equipoVisitante(), p.fechaHora(),
                    e.nombre(), e.ciudad(), contar(asientos, "LIBRE"), contar(asientos, "RESERVADO"),
                    contar(asientos, "VENDIDO"), asientos);
        });
    }

    /**
     * Funcionalidad 4: "Resumen de Ventas de un Partido".
     */
    public ReporteVentas reporte(String partido) throws ExcepcionServicio {
        String codigo = ServicioValidacion.codigo(partido, "código de partido", 10);
        return bd.transaccion(cn -> {
            Partido p = partido(cn, codigo);
            Estadio e = estadioDao.buscar(cn, p.estadioCodigo()).orElseThrow();
            List<ReporteVentas.Fila> filas = facturaDao.ventasPorLocalidad(cn, codigo);
            return new ReporteVentas(codigo, p.equipoLocal() + " vs " + p.equipoVisitante(), p.fechaHora(),
                    e.nombre(), filas, filas.stream().mapToInt(ReporteVentas.Fila::vendidos).sum(),
                    filas.stream().map(ReporteVentas.Fila::totalRecaudado).reduce(BigDecimal.ZERO, BigDecimal::add));
        });
    }

    private Partido partido(Connection cn, String codigo) throws SQLException, ExcepcionServicio {
        return partidoDao.buscar(cn, codigo).orElseThrow(() -> new ExcepcionServicio(CodigoError.PAR_001));
    }

    private static int contar(List<AsientoMapa> asientos, String estado) {
        return (int) asientos.stream().filter(a -> estado.equals(a.estado())).count();
    }
}
