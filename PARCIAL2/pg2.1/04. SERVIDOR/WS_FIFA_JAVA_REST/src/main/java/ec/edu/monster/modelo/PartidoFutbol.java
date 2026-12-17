package ec.edu.monster.modelo;

import java.time.LocalDateTime;

/**
 * Fila de PARTIDO_FUTBOL (punto 1 del PDF). El estadio es el "lugar" del partido.
 *
 * @author carlo
 */
public record PartidoFutbol(String codigo, String equipoLocal, String equipoVisitante, LocalDateTime fechaHora,
        String estadioCodigo) {
}
