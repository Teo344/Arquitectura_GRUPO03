package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Un monto en dólares convertido a otra moneda con la tasa de Frankfurter.
 * Es informativo: se cobra siempre en dólares.
 *
 * @author Mateo Criollo
 */
public record Conversion(BigDecimal monto, String de, String a, BigDecimal tasa, BigDecimal convertido,
        LocalDate fechaTasa, boolean desdeCache) {
}
