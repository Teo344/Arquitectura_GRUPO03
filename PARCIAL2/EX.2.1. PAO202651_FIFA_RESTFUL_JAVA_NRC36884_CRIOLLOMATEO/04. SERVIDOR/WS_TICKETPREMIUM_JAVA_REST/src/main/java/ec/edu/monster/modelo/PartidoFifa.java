package ec.edu.monster.modelo;

import java.time.LocalDateTime;

/**
 * Partido disponible según la Federación (servicio 3).
 *
 * @author Mateo Criollo
 */
public record PartidoFifa(String codigo, String equipoLocal, String equipoVisitante, LocalDateTime fechaHora,
        String estadioCodigo) {
}
