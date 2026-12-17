package ec.edu.monster.servicios;

import static ec.edu.monster.modelo.Totales.redondear;

import ec.edu.monster.modelo.Factura;
import ec.edu.monster.modelo.Totales;
import java.math.BigDecimal;

/**
 * Totales de la factura (PDF, "Facturación"): subtotal = suma de los precios; 12 % de descuento solo
 * si se paga en efectivo; IVA 15 % sobre (subtotal − descuento). Ejemplo del PDF: 200.00 en efectivo
 * da descuento 24.00, IVA 26.40 y total 202.40.
 *
 * @author carlo
 */
public final class CalculadoraFactura {

    private CalculadoraFactura() {
    }

    public static Totales calcular(BigDecimal subtotal, String formaPago, BigDecimal porcentajeIva, BigDecimal porcentajeDescuento) {
        BigDecimal descuento = Factura.EFECTIVO.equals(formaPago) ? porcentaje(subtotal, porcentajeDescuento) : redondear(BigDecimal.ZERO);
        BigDecimal iva = porcentaje(subtotal.subtract(descuento), porcentajeIva);
        return new Totales(subtotal, descuento, iva, subtotal.subtract(descuento).add(iva));
    }

    private static BigDecimal porcentaje(BigDecimal valor, BigDecimal porcentaje) {
        return redondear(valor.multiply(porcentaje).movePointLeft(2));
    }
}
