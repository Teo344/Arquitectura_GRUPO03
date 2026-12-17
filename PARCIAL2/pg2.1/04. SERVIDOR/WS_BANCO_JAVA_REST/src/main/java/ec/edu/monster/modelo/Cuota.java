package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Una fila de la tabla de amortización (formato del PDF: # cuota, valor, interés, capital y saldo).
 *
 * @author carlo
 */
public record Cuota(int numero, BigDecimal valorCuota, BigDecimal interesPagado, BigDecimal capitalPagado,
        BigDecimal saldo, LocalDate fechaPago) {
}
