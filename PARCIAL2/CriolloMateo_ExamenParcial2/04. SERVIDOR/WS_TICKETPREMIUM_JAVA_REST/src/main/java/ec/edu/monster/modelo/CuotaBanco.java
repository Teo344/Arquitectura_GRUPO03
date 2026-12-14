package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Fila de la tabla de amortización del Core (# Cuota, Valor Cuota, Interés
 * Pagado, Capital Pagado, Saldo).
 *
 * @author Mateo Criollo
 */
public record CuotaBanco(int numero, BigDecimal valorCuota, BigDecimal interes, BigDecimal capital,
        BigDecimal saldo, LocalDate fechaPago) {
}
