package ec.edu.monster.vista;

import ec.edu.monster.integracion.DatosBanco;
import java.math.BigDecimal;
import java.util.List;

/**
 * Evaluación del Banco; alcanza: el total de la compra no pasa del monto máximo.
 *
 * @author carlo
 */
public class EvaluacionCreditoDto {

    public boolean sujetoCredito;
    public List<String> motivos;
    public BigDecimal montoMaximo;
    public boolean alcanza;
    public DatosBanco.Credito simulacion;
}
