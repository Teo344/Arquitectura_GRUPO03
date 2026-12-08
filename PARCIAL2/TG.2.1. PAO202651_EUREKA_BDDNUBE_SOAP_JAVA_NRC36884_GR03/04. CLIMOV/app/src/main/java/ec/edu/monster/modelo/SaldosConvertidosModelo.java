package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.util.List;

/** Saldos del cliente convertidos a otra moneda (RF-10), con el total y el aviso del servidor. */
public class SaldosConvertidosModelo {

    private final String monedaDestino;
    private final List<SaldoConvertidoModelo> saldos;
    private final BigDecimal total;
    private final String advertencia;

    public SaldosConvertidosModelo(String monedaDestino, List<SaldoConvertidoModelo> saldos,
            BigDecimal total, String advertencia) {
        this.monedaDestino = monedaDestino;
        this.saldos = saldos;
        this.total = total;
        this.advertencia = advertencia;
    }

    public String getMonedaDestino() {
        return monedaDestino;
    }

    public List<SaldoConvertidoModelo> getSaldos() {
        return saldos;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getAdvertencia() {
        return advertencia;
    }
}
