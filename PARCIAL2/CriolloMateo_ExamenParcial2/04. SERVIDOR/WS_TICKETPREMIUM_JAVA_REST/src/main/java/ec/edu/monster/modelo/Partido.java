package ec.edu.monster.modelo;

import java.time.LocalDateTime;

/**
 * Partido del catálogo de TicketPremium (mismos códigos que la Federación).
 *
 * @author Mateo Criollo
 */
public record Partido(String codigo, String equipoLocal, String equipoVisitante, LocalDateTime fechaHora,
        String estadioCodigo) {
}
