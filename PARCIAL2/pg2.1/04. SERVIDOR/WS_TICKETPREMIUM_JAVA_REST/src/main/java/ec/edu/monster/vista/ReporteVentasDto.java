package ec.edu.monster.vista;

import ec.edu.monster.modelo.VentaLocalidad;
import java.math.BigDecimal;
import java.util.List;

/**
 * Resumen de ventas de un partido.
 *
 * @author carlo
 */
public class ReporteVentasDto {

    public PartidoDto partido;
    public List<VentaLocalidad> localidades;
    public int totalAsientos;
    public int totalVendidos;
    public BigDecimal totalRecaudado;
}
