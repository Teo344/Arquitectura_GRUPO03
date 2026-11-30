package ec.edu.monster.model;

import java.math.BigDecimal;

/**
 * Una fila de "Mis saldos convertidos" (mashup MySQL + Frankfurter, INT01 e INT02): el saldo
 * de la cuenta tal como está en la base y su equivalente en otra moneda. Si la API no
 * respondió, {@code conversion} es null y la vista muestra igual el saldo (INT03).
 */
public final class SaldoConvertido {

    private final String codigoCuenta;
    private final String moneda;
    private final BigDecimal saldo;
    private final String estado;
    private final ResultadoConversion conversion;

    public SaldoConvertido(String codigoCuenta, String moneda, BigDecimal saldo, String estado,
            ResultadoConversion conversion) {
        this.codigoCuenta = codigoCuenta;
        this.moneda = moneda;
        this.saldo = saldo;
        this.estado = estado;
        this.conversion = conversion;
    }

    public String getCodigoCuenta() {
        return codigoCuenta;
    }

    /** Código ISO de la cuenta (PEN o USD). */
    public String getMoneda() {
        return moneda;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public String getEstado() {
        return estado;
    }

    /** Conversión del saldo o null si no se pudo obtener la tasa. */
    public ResultadoConversion getConversion() {
        return conversion;
    }

    public boolean isConvertido() {
        return conversion != null;
    }
}
