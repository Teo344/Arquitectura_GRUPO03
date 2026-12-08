package ec.edu.monster.modelo;

import java.math.BigDecimal;

/** Pago con QR / comprobante (RF-16 a RF-19). */
public record PagoModelo(String referencia, String fechaPago, String cliente, String cuentaOrigen,
        String establecimiento, String cuentaDestino, BigDecimal importe, String moneda, String estado,
        Integer movDebito, Integer movCredito) {
}
