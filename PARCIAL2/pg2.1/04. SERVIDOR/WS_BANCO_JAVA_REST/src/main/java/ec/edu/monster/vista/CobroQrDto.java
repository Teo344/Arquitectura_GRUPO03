package ec.edu.monster.vista;

import java.math.BigDecimal;

/**
 * Cobro QR; contenidoQr es la URL que lleva el código.
 *
 * @author carlo
 */
public class CobroQrDto {

    public String token;
    public String cuentaDestino;
    public String beneficiario;
    public BigDecimal importe;
    public String concepto;
    public String referencia;
    public String estado;
    public String fechaCreacion;
    public String fechaVencimiento;
    public String fechaPago;
    public String contenidoQr;
    public boolean repetido;
}
