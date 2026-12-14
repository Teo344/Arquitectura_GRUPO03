package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Cuenta del cliente en el banco (para pagar con QR).
 *
 * @author Mateo Criollo
 */
public record CuentaBanco(String numero, String tipo, BigDecimal saldo) {
}
