package ec.edu.monster.modelo;

import java.time.LocalDateTime;

/**
 * PARTIDO_FUTBOL del enunciado. El lugar es el código del estadio, que
 * TicketPremium administra en su propio catálogo.
 *
 * @author Mateo Criollo
 */
public record Partido(String codigo, String equipoLocal, String equipoVisitante, LocalDateTime fechaHora,
        String estadioCodigo) {
}
