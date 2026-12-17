package ec.edu.monster.vista;

import java.math.BigDecimal;
import java.util.List;

/**
 * Evaluación de sujeto de crédito con los motivos de rechazo y el monto máximo.
 *
 * @author carlo
 */
public class EvaluacionDto {

    public String cedula;
    public String cliente;
    public boolean sujetoCredito;
    public List<MotivoDto> motivos;
    public BigDecimal promedioDepositos;
    public BigDecimal promedioRetiros;
    public BigDecimal montoMaximo;
}
