package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.util.List;

/**
 * Resultado de verificar si una persona es sujeto de crédito y su monto máximo.
 *
 * @author carlo
 */
public record EvaluacionCredito(String cedula, String cliente, List<MotivoRechazo> motivos, BigDecimal promedioDepositos,
        BigDecimal promedioRetiros, BigDecimal montoMaximo) {

    public boolean sujetoCredito() {
        return motivos.isEmpty();
    }
}
