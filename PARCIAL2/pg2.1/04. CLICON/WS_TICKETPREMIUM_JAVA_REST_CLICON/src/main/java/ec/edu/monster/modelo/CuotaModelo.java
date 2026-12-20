package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Una fila de la tabla de amortización: # cuota, valor cuota, interés pagado, capital pagado, saldo,
 * cuándo vence y, si ya se pagó, cuándo.
 *
 * @author Antonio Revilla
 */
public class CuotaModelo {

    private final int numero;
    private final BigDecimal valorCuota;
    private final BigDecimal interes;
    private final BigDecimal capital;
    private final BigDecimal saldo;
    private final String fechaPago;
    private final boolean pagada;
    private final String fechaCancelacion;

    public CuotaModelo(int numero, BigDecimal valorCuota, BigDecimal interes, BigDecimal capital, BigDecimal saldo,
            String fechaPago, boolean pagada, String fechaCancelacion) {
        this.numero = numero;
        this.valorCuota = valorCuota;
        this.interes = interes;
        this.capital = capital;
        this.saldo = saldo;
        this.fechaPago = fechaPago;
        this.pagada = pagada;
        this.fechaCancelacion = fechaCancelacion;
    }

    public int getNumero() {
        return numero;
    }

    public BigDecimal getValorCuota() {
        return valorCuota;
    }

    public BigDecimal getInteres() {
        return interes;
    }

    public BigDecimal getCapital() {
        return capital;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public String getFechaPago() {
        return fechaPago;
    }

    public boolean isPagada() {
        return pagada;
    }

    public String getFechaCancelacion() {
        return fechaCancelacion;
    }
}
