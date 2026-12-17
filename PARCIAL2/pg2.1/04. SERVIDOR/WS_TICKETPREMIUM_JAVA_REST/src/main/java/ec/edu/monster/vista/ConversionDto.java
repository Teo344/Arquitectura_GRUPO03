package ec.edu.monster.vista;

import ec.edu.monster.modelo.Totales;
import java.math.BigDecimal;

/**
 * Los totales de una factura en otra moneda.
 *
 * @author carlo
 */
public class ConversionDto {

    public String moneda;
    public BigDecimal tasa;
    public String fecha;
    public String proveedor;
    public String aviso;
    public Totales totales;
}
