package ec.edu.monster.vista;

import java.math.BigDecimal;

/**
 * Cobro QR con la factura a la que pertenece.
 *
 * @author carlo
 */
public class CobroQrDto {

    public String token;
    public String factura;
    public String estadoFactura;
    public String cliente;
    public String beneficiario;
    public BigDecimal importe;
    public String concepto;
    public String estado;
    public String fechaVencimiento;
    public String contenidoQr;
}
