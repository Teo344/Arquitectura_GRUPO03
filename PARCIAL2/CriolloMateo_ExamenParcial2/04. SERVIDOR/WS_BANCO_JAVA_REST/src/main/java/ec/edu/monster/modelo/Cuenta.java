package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Cuenta bancaria de un cliente.
 *
 * @author Mateo Criollo
 */
public record Cuenta(String numero, String tipo, BigDecimal saldo) {
}
