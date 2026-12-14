package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Una fila de la tabla de amortización (# Cuota, Valor Cuota, Interés Pagado,
 * Capital Pagado, Saldo).
 *
 * @author Mateo Criollo
 */
public record Cuota(int numero, BigDecimal valorCuota, BigDecimal interes, BigDecimal capital, BigDecimal saldo,
        LocalDate fechaPago) {
}
