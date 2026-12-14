package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.util.List;

/**
 * Respuesta del Core a "¿es sujeto de crédito?", con el monto máximo.
 *
 * @author Mateo Criollo
 */
public record EvaluacionBanco(String cedula, String nombre, boolean sujetoCredito, List<String> motivos,
        BigDecimal montoMaximo) {
}
