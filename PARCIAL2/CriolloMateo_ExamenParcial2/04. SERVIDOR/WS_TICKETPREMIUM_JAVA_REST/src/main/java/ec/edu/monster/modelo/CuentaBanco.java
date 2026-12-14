package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Cuenta del cliente en el banco, para elegir desde cuál paga con QR.
 *
 * @author Mateo Criollo
 */
public record CuentaBanco(String numero, String tipo, BigDecimal saldo) {
}
