package ec.edu.monster.modelo;

import java.time.LocalDateTime;

/**
 * Fila de Partidos con el nombre y la ciudad del estadio.
 *
 * @author carlo
 */
public record Partido(String codigo, String equipoLocal, String equipoVisitante, LocalDateTime fechaHora, String estadioCodigo,
        String estadio, String ciudad) {

    public String equipos() {
        return equipoLocal + " vs " + equipoVisitante;
    }
}
