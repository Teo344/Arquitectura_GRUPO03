package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.util.List;

/** Saldos del cliente convertidos a otra moneda (RF-10). saldoConvertido es null si no hubo tasa. */
public record SaldosConvertidosModelo(String monedaDestino, List<SaldoConvertido> saldos, BigDecimal total,
        String advertencia) {

    public record SaldoConvertido(String cuenta, String moneda, BigDecimal saldo, BigDecimal saldoConvertido) {
    }
}
