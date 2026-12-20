package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Una fila de la tabla de amortización (formato del PDF: # cuota, valor, interés, capital y saldo).
 * fechaPago es el vencimiento; fechaCancelacion, cuándo se pagó (null si está pendiente).
 *
 * @author carlo
 */
public record Cuota(int numero, BigDecimal valorCuota, BigDecimal interesPagado, BigDecimal capitalPagado,
        BigDecimal saldo, LocalDate fechaPago, LocalDateTime fechaCancelacion) {

    public Cuota(int numero, BigDecimal valorCuota, BigDecimal interesPagado, BigDecimal capitalPagado,
            BigDecimal saldo, LocalDate fechaPago) {
        this(numero, valorCuota, interesPagado, capitalPagado, saldo, fechaPago, null);
    }

    public boolean pagada() {
        return fechaCancelacion != null;
    }
}
