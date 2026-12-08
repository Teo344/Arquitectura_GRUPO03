package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Saldo de una cuenta del cliente y su equivalente en otra moneda (RF-10). saldoConvertido y
 * tasa llegan nulos si el servidor no pudo obtener la tasa.
 */
public class SaldoConvertidoModelo {

    private final String cuenta;
    private final String moneda;
    private final BigDecimal saldo;
    private final String monedaDestino;
    private final BigDecimal saldoConvertido;
    private final BigDecimal tasa;

    public SaldoConvertidoModelo(String cuenta, String moneda, BigDecimal saldo, String monedaDestino,
            BigDecimal saldoConvertido, BigDecimal tasa) {
        this.cuenta = cuenta;
        this.moneda = moneda;
        this.saldo = saldo;
        this.monedaDestino = monedaDestino;
        this.saldoConvertido = saldoConvertido;
        this.tasa = tasa;
    }

    public String getCuenta() {
        return cuenta;
    }

    public String getMoneda() {
        return moneda;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public String getMonedaDestino() {
        return monedaDestino;
    }

    public BigDecimal getSaldoConvertido() {
        return saldoConvertido;
    }

    public BigDecimal getTasa() {
        return tasa;
    }
}
