package ec.edu.monster.vista;

import ec.edu.monster.modelo.LocalidadPartido;
import ec.edu.monster.modelo.PartidoFutbol;
import ec.edu.monster.modelo.ResultadoDisponibilidad;
import java.time.format.DateTimeFormatter;

/**
 * Del modelo a los DTO del JSON.
 *
 * @author carlo
 */
public final class Mapeador {

    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private Mapeador() {
    }

    public static PartidoDto partido(PartidoFutbol p) {
        PartidoDto dto = new PartidoDto();
        dto.codigo = p.codigo();
        dto.equipoLocal = p.equipoLocal();
        dto.equipoVisitante = p.equipoVisitante();
        dto.fechaHora = p.fechaHora().format(FECHA_HORA);
        dto.estadioCodigo = p.estadioCodigo();
        return dto;
    }

    public static LocalidadDto localidad(LocalidadPartido l) {
        LocalidadDto dto = new LocalidadDto();
        dto.codigo = l.codigo();
        dto.descripcion = l.descripcion();
        dto.partidoCodigo = l.partidoCodigo();
        dto.disponibilidad = l.disponibilidad();
        dto.precio = l.precio();
        return dto;
    }

    public static DisponibilidadDto disponibilidad(ResultadoDisponibilidad r) {
        DisponibilidadDto dto = new DisponibilidadDto();
        dto.localidad = r.localidad().codigo();
        dto.referencia = r.referencia();
        dto.cantidad = r.cantidad();
        dto.disponibilidad = r.localidad().disponibilidad();
        dto.repetida = r.repetida();
        return dto;
    }
}
