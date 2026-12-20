package ec.edu.monster.vista;

import java.math.BigDecimal;
import java.util.List;

/**
 * Crédito o simulación (sin codigo). En los listados no lleva las cuotas.
 *
 * @author carlo
 */
public class CreditoDto {

    public Integer codigo;
    public String cedula;
    public String cliente;
    public BigDecimal monto;
    public int plazoMeses;
    public BigDecimal tasaAnual;
    public BigDecimal cuota;
    public String fechaAprobacion;
    public String estado;
    public String referencia;
    public BigDecimal totalIntereses;
    public BigDecimal totalPagar;
    public int cuotasPagadas;
    public BigDecimal saldoPendiente;
    public boolean repetido;
    public List<CuotaDto> cuotas;
}
