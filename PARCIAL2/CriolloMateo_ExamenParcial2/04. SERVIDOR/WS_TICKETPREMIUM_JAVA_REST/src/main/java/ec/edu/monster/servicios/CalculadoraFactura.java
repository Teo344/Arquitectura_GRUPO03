package ec.edu.monster.servicios;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Totales de la factura. Sin base de datos, para poder probarlo solo.
 * <ul>
 * <li>Efectivo: descuento del porcentaje configurado (12 %) sobre el subtotal.</li>
 * <li>IVA sobre (subtotal - descuento).</li>
 * <li>Total = subtotal - descuento + IVA (lo mismo que exige el CHECK de la tabla).</li>
 * </ul>
 *
 * @author Mateo Criollo
 */
public final class CalculadoraFactura {

    private static final BigDecimal CIEN = new BigDecimal("100");

    public record Totales(BigDecimal subtotal, BigDecimal descuento, BigDecimal iva, BigDecimal total) {
    }

    private CalculadoraFactura() {
    }

    public static Totales totales(BigDecimal subtotal, String metodoPago, BigDecimal porcentajeDescuento,
            BigDecimal porcentajeIva) {
        BigDecimal sub = subtotal.setScale(2, RoundingMode.HALF_UP);
        BigDecimal descuento = "EFECTIVO".equals(metodoPago)
                ? porcentaje(sub, porcentajeDescuento) : BigDecimal.ZERO.setScale(2);
        BigDecimal iva = porcentaje(sub.subtract(descuento), porcentajeIva);
        return new Totales(sub, descuento, iva, sub.subtract(descuento).add(iva));
    }

    private static BigDecimal porcentaje(BigDecimal valor, BigDecimal porcentaje) {
        return valor.multiply(porcentaje).divide(CIEN, 2, RoundingMode.HALF_UP);
    }
}
