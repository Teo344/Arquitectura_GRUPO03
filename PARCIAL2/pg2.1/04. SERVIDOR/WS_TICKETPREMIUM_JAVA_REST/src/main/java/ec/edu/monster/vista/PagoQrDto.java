package ec.edu.monster.vista;

import java.math.BigDecimal;

/**
 * Pago de un cobro QR.
 *
 * @author carlo
 */
public class PagoQrDto {

    public String token;
    public String factura;
    public String estadoFactura;
    public String cuentaOrigen;
    public BigDecimal importe;
    public BigDecimal saldoCuentaOrigen;
    public String fecha;
    public boolean repetido;
}
