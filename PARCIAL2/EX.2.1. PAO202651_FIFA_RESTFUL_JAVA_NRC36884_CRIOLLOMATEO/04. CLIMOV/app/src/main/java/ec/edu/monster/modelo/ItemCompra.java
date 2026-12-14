package ec.edu.monster.modelo;


/**
 * Boleto que se compra: el asiento y quién se sentará (vacío = el comprador).
 *
 * @author Mateo Criollo
 */
public record ItemCompra(String asiento, String ocupante) {
}
