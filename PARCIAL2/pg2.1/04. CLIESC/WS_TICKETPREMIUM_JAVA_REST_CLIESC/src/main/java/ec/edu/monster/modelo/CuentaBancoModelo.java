package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Cuenta del cliente en el banco, para pagar con QR o abonar las cuotas de un crédito.
 *
 * @author Antonio Revilla
 */
public class CuentaBancoModelo {

    private final String numCuenta;
    private final String tipo;
    private final BigDecimal saldo;

    public CuentaBancoModelo(String numCuenta, String tipo, BigDecimal saldo) {
        this.numCuenta = numCuenta;
        this.tipo = tipo;
        this.saldo = saldo;
    }

    public String getNumCuenta() {
        return numCuenta;
    }

    public String getTipo() {
        return tipo;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public boolean alcanza(BigDecimal importe) {
        return saldo != null && importe != null && saldo.compareTo(importe) >= 0;
    }
}
