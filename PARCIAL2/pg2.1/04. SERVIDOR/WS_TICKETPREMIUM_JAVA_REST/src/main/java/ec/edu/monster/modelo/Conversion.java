package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Importe convertido a otra moneda. aviso indica que la tasa es la última conocida.
 *
 * @author carlo
 */
public record Conversion(String origen, String destino, BigDecimal tasa, BigDecimal importe, BigDecimal convertido, String fecha,
        String proveedor, String aviso) {
}
