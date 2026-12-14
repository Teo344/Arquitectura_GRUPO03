package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.util.List;

/**
 * Si el cliente es sujeto de crédito y su monto máximo.
 *
 * @author Mateo Criollo
 */
public record EvaluacionBanco(String cedula, String nombre, boolean sujetoCredito, List<String> motivos,
        BigDecimal montoMaximo) {
}
