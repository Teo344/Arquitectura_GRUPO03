package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Fila de la tabla de amortización.
 *
 * @author Mateo Criollo
 */
public record CuotaBanco(int numero, BigDecimal valorCuota, BigDecimal interes, BigDecimal capital, BigDecimal saldo,
        String fechaPago) {
}
