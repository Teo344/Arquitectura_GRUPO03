package ec.edu.monster.modelo;

import java.util.List;

/**
 * Resultado de un decremento: cuántos boletos se vendieron y cuánto queda.
 *
 * @author Mateo Criollo
 */
public record Decremento(String localidadCodigo, int cantidad, int disponibilidad, List<String> asientos) {
}
