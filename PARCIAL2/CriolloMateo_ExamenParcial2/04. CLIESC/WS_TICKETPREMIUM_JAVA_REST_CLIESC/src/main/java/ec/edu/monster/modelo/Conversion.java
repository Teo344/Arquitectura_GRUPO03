package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Monto en dólares convertido a otra moneda (Frankfurter). Solo informativo.
 *
 * @author Mateo Criollo
 */
public record Conversion(BigDecimal monto, String de, String a, BigDecimal tasa, BigDecimal convertido,
        String fechaTasa, boolean desdeCache) {
}
