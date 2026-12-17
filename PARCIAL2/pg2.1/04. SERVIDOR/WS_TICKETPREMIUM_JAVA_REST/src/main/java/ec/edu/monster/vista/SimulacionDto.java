package ec.edu.monster.vista;

import ec.edu.monster.modelo.Totales;
import java.util.List;

/**
 * Simulación de una compra, sin guardar nada.
 *
 * @author carlo
 */
public class SimulacionDto {

    public String clienteCedula;
    public String cliente;
    public String formaPago;
    public Integer plazoMeses;
    public List<ItemCarritoDto> items;
    public Totales totales;
    public EvaluacionCreditoDto credito;
    public ConversionDto conversion;
}
