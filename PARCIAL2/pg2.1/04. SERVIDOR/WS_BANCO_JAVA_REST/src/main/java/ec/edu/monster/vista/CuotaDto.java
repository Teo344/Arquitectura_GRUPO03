package ec.edu.monster.vista;

import java.math.BigDecimal;

/**
 * Fila de la tabla de amortización. fechaPago es yyyy-MM-dd.
 *
 * @author carlo
 */
public class CuotaDto {

    public int numero;
    public BigDecimal valorCuota;
    public BigDecimal interesPagado;
    public BigDecimal capitalPagado;
    public BigDecimal saldo;
    public String fechaPago;
}
