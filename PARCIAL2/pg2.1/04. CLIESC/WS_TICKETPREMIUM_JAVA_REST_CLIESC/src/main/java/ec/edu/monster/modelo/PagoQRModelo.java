package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Pago con código QR de una factura. referencia: el token del cobro. estado: el de la factura (PAGADA,
 * PENDIENTE_QR o ANULADA). La cuenta debitada solo llega en el comprobante del banco.
 *
 * @author Antonio Revilla
 */
public class PagoQRModelo {

    private final String referencia;
    private final String factura;
    private final String fecha;
    private final String cedula;
    private final String cliente;
    private final String cuentaOrigen;
    private final BigDecimal importe;
    private final BigDecimal saldoCuenta;
    private final String estado;

    public PagoQRModelo(String referencia, String factura, String fecha, String cedula, String cliente,
            String cuentaOrigen, BigDecimal importe, BigDecimal saldoCuenta, String estado) {
        this.referencia = referencia;
        this.factura = factura;
        this.fecha = fecha;
        this.cedula = cedula;
        this.cliente = cliente;
        this.cuentaOrigen = cuentaOrigen;
        this.importe = importe;
        this.saldoCuenta = saldoCuenta;
        this.estado = estado;
    }

    public String getReferencia() {
        return referencia;
    }

    public String getFactura() {
        return factura;
    }

    public String getFecha() {
        return fecha;
    }

    public String getCedula() {
        return cedula;
    }

    public String getCliente() {
        return cliente;
    }

    public String getCuentaOrigen() {
        return cuentaOrigen;
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public BigDecimal getSaldoCuenta() {
        return saldoCuenta;
    }

    public String getEstado() {
        return estado;
    }

    public boolean isCompletado() {
        return "PAGADA".equals(estado);
    }

    public boolean isPendiente() {
        return "PENDIENTE_QR".equals(estado);
    }

    /** Completado, Pendiente o Anulado. */
    public String getEstadoTexto() {
        return isCompletado() ? "Completado" : isPendiente() ? "Pendiente" : "Anulado";
    }
}
