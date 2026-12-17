package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Pago de un cobro QR (tabla PagosQr), con el saldo que queda en la cuenta de origen.
 *
 * @author carlo
 */
public record PagoQr(String token, String cuentaOrigen, String claveIdempotencia, BigDecimal importe, LocalDateTime fecha,
        int movimientoDebito, int movimientoCredito, BigDecimal saldoOrigen, boolean repetido) {

    public PagoQr comoRepetido() {
        return new PagoQr(token, cuentaOrigen, claveIdempotencia, importe, fecha, movimientoDebito, movimientoCredito, saldoOrigen, true);
    }
}
