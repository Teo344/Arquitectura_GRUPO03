package ec.edu.monster.vista;

import java.math.BigDecimal;

/**
 * Pago de un cobro QR.
 *
 * @author carlo
 */
public class PagoQrDto {

    public String token;
    public String cuentaOrigen;
    public BigDecimal importe;
    public String fecha;
    public int movimientoDebito;
    public int movimientoCredito;
    public BigDecimal saldoCuentaOrigen;
    public boolean repetido;
}
