package ec.edu.monster.servicios;

import ec.edu.monster.datos.LocalidadDao;
import ec.edu.monster.datos.PartidoDao;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.LocalidadPartido;
import ec.edu.monster.modelo.PartidoFutbol;
import ec.edu.monster.vista.SolicitudLocalidadFifaDto;
import ec.edu.monster.vista.SolicitudPartidoFifaDto;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Partidos disponibles (punto 3 del PDF) y localidades con disponibilidad (punto 4).
 *
 * @author carlo
 */
@ApplicationScoped
public class ServicioPartido {

    private final PartidoDao partidoDao = new PartidoDao();
    private final LocalidadDao localidadDao = new LocalidadDao();
    private final ServicioValidacion validacion = new ServicioValidacion();

    /** Fecha que hace de "hoy"; vacía = la del servidor de base de datos. */
    @Inject
    @ConfigProperty(name = "fifa.fecha-referencia")
    Optional<String> fechaReferencia;

    public List<PartidoFutbol> disponibles() {
        LocalDateTime hoy = fechaReferencia.filter(f -> !f.isBlank()).map(validacion::validarFechaHora).orElse(null);
        return Transaccion.consultar(cn -> partidoDao.disponibles(cn, hoy));
    }

    public PartidoFutbol partido(String codigo) {
        String c = validacion.validarCodigo(codigo);
        return Transaccion.consultar(cn -> existente(cn, c));
    }

    public List<LocalidadPartido> localidades(String partido) {
        String c = validacion.validarCodigo(partido);
        return Transaccion.consultar(cn -> {
            existente(cn, c);
            return localidadDao.conDisponibilidad(cn, c);
        });
    }

    public LocalidadPartido localidad(String codigo) {
        String c = validacion.validarCodigo(codigo);
        return Transaccion.consultar(cn -> {
            LocalidadPartido localidad = localidadDao.buscar(cn, c);
            if (localidad == null) {
                throw new ExcepcionServicio(CodigoError.FIFA_002);
            }
            return localidad;
        });
    }

    /** Sincroniza un partido y sus localidades creadas o editadas desde TicketPremium. */
    public PartidoFutbol sincronizar(SolicitudPartidoFifaDto s) {
        if (s == null) {
            throw new ExcepcionServicio(CodigoError.DATA_001);
        }
        PartidoFutbol partido = new PartidoFutbol(mayusculas(validacion.validarCodigo(s.codigo)),
                validacion.validarTexto(s.equipoLocal), validacion.validarTexto(s.equipoVisitante),
                validacion.validarFechaHora(s.fechaHora), mayusculas(validacion.validarTexto(s.estadioCodigo)));
        return Transaccion.ejecutar(cn -> {
            if (partidoDao.buscar(cn, partido.codigo()) == null) {
                partidoDao.insertar(cn, partido);
            } else {
                partidoDao.actualizar(cn, partido);
            }
            for (SolicitudLocalidadFifaDto localidad : s.localidades == null ? List.<SolicitudLocalidadFifaDto>of() : s.localidades) {
                sincronizarLocalidad(cn, partido.codigo(), localidad);
            }
            return partido;
        });
    }

    /** Elimina el partido si no tiene ventas; si las tiene (o no existe) no hace nada. */
    public void eliminar(String codigo) {
        String c = mayusculas(validacion.validarCodigo(codigo));
        Transaccion.ejecutar(cn -> {
            if (partidoDao.buscar(cn, c) != null && !partidoDao.tieneVentas(cn, c)) {
                localidadDao.eliminarPorPartido(cn, c);
                partidoDao.eliminar(cn, c);
            }
            return null;
        });
    }

    /** Una localidad sin código, capacidad o precio válidos se omite. */
    private void sincronizarLocalidad(Connection cn, String partido, SolicitudLocalidadFifaDto l) throws SQLException {
        if (l.codigo == null || l.codigo.isBlank() || l.capacidad <= 0 || l.precioBase == null || l.precioBase.signum() <= 0) {
            return;
        }
        String descripcion = l.descripcion == null || l.descripcion.isBlank() ? l.codigo : l.descripcion.strip();
        LocalidadPartido localidad = new LocalidadPartido(mayusculas(l.codigo.strip()), descripcion, partido, l.capacidad, l.precioBase);
        if (localidadDao.buscar(cn, localidad.codigo()) == null) {
            localidadDao.insertar(cn, localidad);
        } else {
            localidadDao.actualizarDatos(cn, localidad);
        }
    }

    private PartidoFutbol existente(Connection cn, String codigo) throws SQLException {
        PartidoFutbol partido = partidoDao.buscar(cn, codigo);
        if (partido == null) {
            throw new ExcepcionServicio(CodigoError.FIFA_001);
        }
        return partido;
    }

    private static String mayusculas(String valor) {
        return valor.toUpperCase(Locale.ROOT);
    }
}
