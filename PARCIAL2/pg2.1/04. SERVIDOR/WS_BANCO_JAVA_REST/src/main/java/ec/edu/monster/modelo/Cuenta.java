package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Cuenta bancaria (tabla Cuentas).
 *
 * @author carlo
 */
public record Cuenta(String numero, String clienteId, String tipo, BigDecimal saldo) {

    public boolean esDe(Cliente cliente) {
        return cliente != null && cliente.id().equalsIgnoreCase(clienteId);
    }
}
