package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.util.List;

/**
 * Crédito que aprobó el banco para una factura, con su amortización.
 *
 * @author Mateo Criollo
 */
public record CreditoBanco(int codigo, String cedula, BigDecimal monto, int plazoMeses, BigDecimal tasaAnual,
        String fechaAprobacion, String estado, String referencia, List<CuotaBanco> cuotas) {
}
