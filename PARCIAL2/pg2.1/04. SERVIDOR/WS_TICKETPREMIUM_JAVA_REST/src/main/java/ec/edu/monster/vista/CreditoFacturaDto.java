package ec.edu.monster.vista;

import ec.edu.monster.integracion.DatosBanco;
import java.math.BigDecimal;
import java.util.List;

/**
 * Crédito directo de una factura con su tabla de amortización.
 *
 * @author carlo
 */
public class CreditoFacturaDto {

    public int codigo;
    public int plazoMeses;
    public BigDecimal tasaAnual;
    public BigDecimal cuota;
    public BigDecimal totalIntereses;
    public BigDecimal totalPagar;
    public String estado;
    public List<DatosBanco.Cuota> cuotas;
}
