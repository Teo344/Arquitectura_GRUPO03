package ec.edu.monster.modelo;

/**
 * Asiento de una localidad. Para la Federación solo hay LIBRE o VENDIDO; la
 * reserva temporal la lleva TicketPremium.
 *
 * @author Mateo Criollo
 */
public record Asiento(String codigo, String fila, int numero, String estado, String localidadCodigo) {
}
