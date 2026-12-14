package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.util.List;

/**
 * Valores de una compra antes de pagarla.
 *
 * @author Mateo Criollo
 */
public record Cotizacion(String metodoPago, List<Cotizacion.Linea> boletos, BigDecimal subtotal, BigDecimal descuento,
        BigDecimal iva, BigDecimal total) {

    public record Linea(String asiento, String partidoCodigo, String localidad, BigDecimal precio, String ocupante) {
    }
}
