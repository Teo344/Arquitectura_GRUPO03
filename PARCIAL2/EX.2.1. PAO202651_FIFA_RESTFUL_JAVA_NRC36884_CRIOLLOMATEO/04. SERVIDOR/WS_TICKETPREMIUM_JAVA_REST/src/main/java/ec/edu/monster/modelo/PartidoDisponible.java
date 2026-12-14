package ec.edu.monster.modelo;

import java.time.LocalDateTime;

/**
 * Partido disponible (de la Federación) con el estadio del catálogo de
 * TicketPremium: el "lugar" del enunciado.
 *
 * @author Mateo Criollo
 */
public record PartidoDisponible(String codigo, String equipoLocal, String equipoVisitante, LocalDateTime fechaHora,
        String estadioCodigo, String estadio, String ciudad, String paisCodigo) {
}
