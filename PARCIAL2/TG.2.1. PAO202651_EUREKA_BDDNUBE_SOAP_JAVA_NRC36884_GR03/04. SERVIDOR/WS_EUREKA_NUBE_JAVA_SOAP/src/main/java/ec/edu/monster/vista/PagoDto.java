package ec.edu.monster.vista;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;
import java.math.BigDecimal;

/**
 * Pago con QR / comprobante (RF-16 a RF-19). fechaPago en ISO (aaaa-mm-ddThh:mm:ss).
 *
 * @author carlo
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "pago", propOrder = {"referencia", "fechaPago", "codigoCliente", "cliente", "cuentaOrigen", "idEstablecimiento", "nombreEstablecimiento", "cuentaDestino", "token", "importe", "moneda", "estado", "movDebito", "movCredito"})
public class PagoDto {

    public String referencia;
    public String fechaPago;
    public String codigoCliente;
    public String cliente;
    public String cuentaOrigen;
    public long idEstablecimiento;
    public String nombreEstablecimiento;
    public String cuentaDestino;
    public String token;
    public BigDecimal importe;
    public String moneda;
    public String estado;
    public Integer movDebito;
    public Integer movCredito;
}
