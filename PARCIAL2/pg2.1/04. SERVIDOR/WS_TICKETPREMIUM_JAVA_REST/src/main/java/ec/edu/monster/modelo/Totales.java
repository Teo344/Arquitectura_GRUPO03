package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Totales de una factura.
 *
 * @author carlo
 */
public record Totales(BigDecimal subtotal, BigDecimal descuento, BigDecimal iva, BigDecimal total) {

    /** A centavos, con el medio centavo hacia arriba. */
    public static BigDecimal redondear(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }

    /** Los mismos totales en otra moneda. */
    public Totales convertidos(BigDecimal tasa) {
        return new Totales(redondear(subtotal.multiply(tasa)), redondear(descuento.multiply(tasa)),
                redondear(iva.multiply(tasa)), redondear(total.multiply(tasa)));
    }
}
