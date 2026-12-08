package ec.edu.monster.modelo;

import java.math.BigDecimal;

/** Total de las cuentas activas del cliente en una moneda (RF-08). moneda es el código ISO (USD, PEN). */
public class TotalMonedaModelo {

    private final String moneda;
    private final BigDecimal total;

    public TotalMonedaModelo(String moneda, BigDecimal total) {
        this.moneda = moneda;
        this.total = total;
    }

    public String getMoneda() {
        return moneda;
    }

    public BigDecimal getTotal() {
        return total;
    }
}
