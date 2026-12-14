package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Crédito aprobado por el Core, con su tabla de amortización.
 *
 * @author Mateo Criollo
 */
public record CreditoBanco(int codigo, String cedula, BigDecimal monto, int plazoMeses, BigDecimal tasaAnual,
        LocalDateTime fechaAprobacion, String estado, String referencia, List<CuotaBanco> cuotas) {
}
