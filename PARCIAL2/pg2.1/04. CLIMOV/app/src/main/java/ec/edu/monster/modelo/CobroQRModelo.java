package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Cobro con código QR de una factura en el banco. estado: PENDIENTE, PAGADO, ANULADO o VENCIDO.
 * contenido: el texto que lleva el código (una dirección que termina en el token).
 *
 * @author Antonio Revilla
 */
public class CobroQRModelo {

    private final String token;
    private final String factura;
    private final String estadoFactura;
    private final String cliente;
    private final String beneficiario;
    private final BigDecimal importe;
    private final String concepto;
    private final String estado;
    private final String fechaVencimiento;
    private final String contenido;

    public CobroQRModelo(String token, String factura, String estadoFactura, String cliente, String beneficiario,
            BigDecimal importe, String concepto, String estado, String fechaVencimiento, String contenido) {
        this.token = token;
        this.factura = factura;
        this.estadoFactura = estadoFactura;
        this.cliente = cliente;
        this.beneficiario = beneficiario;
        this.importe = importe;
        this.concepto = concepto;
        this.estado = estado;
        this.fechaVencimiento = fechaVencimiento;
        this.contenido = contenido;
    }

    public String getToken() {
        return token;
    }

    public String getFactura() {
        return factura;
    }

    public String getEstadoFactura() {
        return estadoFactura;
    }

    public String getCliente() {
        return cliente;
    }

    public String getBeneficiario() {
        return beneficiario;
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public String getConcepto() {
        return concepto;
    }

    public String getEstado() {
        return estado;
    }

    public String getFechaVencimiento() {
        return fechaVencimiento;
    }

    public String getContenido() {
        return contenido;
    }

    public boolean isPendiente() {
        return "PENDIENTE".equals(estado);
    }

    public boolean isPagado() {
        return "PAGADO".equals(estado);
    }
}
