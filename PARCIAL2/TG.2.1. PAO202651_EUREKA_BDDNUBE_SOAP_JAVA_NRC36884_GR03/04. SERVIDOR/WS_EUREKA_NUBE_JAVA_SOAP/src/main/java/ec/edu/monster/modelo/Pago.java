package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Pago con QR registrado (tabla pagos) con los datos que muestran el comprobante, el historial y
 * los cobros recibidos. movDebito / movCredito: int_movinumero de los movimientos 011 y 012.
 *
 * @author carlo
 */
public record Pago(long id, String referencia, String codigoCliente, String nombreCliente,
        String cuentaOrigen, long idEstablecimiento, String establecimiento, String cuentaDestino,
        long idQr, String token, BigDecimal importe, String moneda, String estado,
        String claveIdempotencia, Integer movDebito, Integer movCredito, LocalDateTime fechaPago) {
}
