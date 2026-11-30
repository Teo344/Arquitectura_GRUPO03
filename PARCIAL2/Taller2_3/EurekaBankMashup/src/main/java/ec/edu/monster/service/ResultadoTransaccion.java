package ec.edu.monster.service;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Comprobante de un depósito o retiro registrado. Se guarda en la sesión para mostrarlo una
 * sola vez después de la redirección, por eso es Serializable.
 *
 * <p>Los getX() existen porque el EL de las JSP de Payara NO lee los componentes de un record:
 * necesita getters de JavaBean.
 */
public record ResultadoTransaccion(TipoTransaccion tipo, String cuenta, String moneda, BigDecimal importe,
                                   BigDecimal saldoAnterior, BigDecimal saldoNuevo, int numeroMovimiento,
                                   LocalDate fecha) implements Serializable {

    public TipoTransaccion getTipo() {
        return tipo;
    }

    public String getCuenta() {
        return cuenta;
    }

    public String getMoneda() {
        return moneda;
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public BigDecimal getSaldoAnterior() {
        return saldoAnterior;
    }

    public BigDecimal getSaldoNuevo() {
        return saldoNuevo;
    }

    public int getNumeroMovimiento() {
        return numeroMovimiento;
    }

    public LocalDate getFecha() {
        return fecha;
    }
}
