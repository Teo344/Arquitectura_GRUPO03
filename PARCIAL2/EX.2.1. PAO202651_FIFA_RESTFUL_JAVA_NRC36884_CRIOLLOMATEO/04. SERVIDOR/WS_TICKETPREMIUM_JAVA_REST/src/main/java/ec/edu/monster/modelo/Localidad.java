package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Localidad de un estadio (catálogo de TicketPremium). El precio que se cobra
 * en cada partido lo da la Federación.
 *
 * @author Mateo Criollo
 */
public record Localidad(String codigo, String descripcion, int capacidad, BigDecimal precioBase,
        String estadioCodigo) {
}
