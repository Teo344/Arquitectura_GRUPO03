package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Cobro con código QR (tabla CobrosQr). "vencido" se calcula al leerlo, con el reloj de la base.
 *
 * @author carlo
 */
public record CobroQr(String token, String cuentaDestino, String beneficiario, BigDecimal importe, String concepto,
        String referencia, String estado, LocalDateTime fechaCreacion, LocalDateTime fechaVencimiento,
        LocalDateTime fechaPago, boolean vencido, boolean repetido) {

    public static final String PENDIENTE = "PENDIENTE";
    public static final String PAGADO = "PAGADO";
    public static final String ANULADO = "ANULADO";

    /** Estado para el cliente: PENDIENTE pasa a VENCIDO cuando ya no se puede pagar. */
    public String estadoVisible() {
        return PENDIENTE.equals(estado) && vencido ? "VENCIDO" : estado;
    }

    public CobroQr comoRepetido() {
        return new CobroQr(token, cuentaDestino, beneficiario, importe, concepto, referencia, estado, fechaCreacion,
                fechaVencimiento, fechaPago, vencido, true);
    }
}
