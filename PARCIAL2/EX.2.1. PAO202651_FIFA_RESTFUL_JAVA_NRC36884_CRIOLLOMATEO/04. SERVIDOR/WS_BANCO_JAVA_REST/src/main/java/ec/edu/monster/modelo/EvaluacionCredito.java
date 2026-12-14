package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.util.List;

/**
 * Respuesta de "sujeto de crédito": si lo es, los motivos cuando no, y el monto
 * máximo (0 si no es sujeto).
 *
 * @author Mateo Criollo
 */
public record EvaluacionCredito(String cedula, String nombre, boolean sujetoCredito, List<String> motivos,
        BigDecimal montoMaximo) {
}
