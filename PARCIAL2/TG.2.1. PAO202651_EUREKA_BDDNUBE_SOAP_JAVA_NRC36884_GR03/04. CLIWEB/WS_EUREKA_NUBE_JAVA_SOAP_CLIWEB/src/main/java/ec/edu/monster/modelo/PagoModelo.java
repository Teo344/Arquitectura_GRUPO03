package ec.edu.monster.modelo;

import java.math.BigDecimal;

/** Pago con QR y su comprobante (RF-16 a RF-19). */
public class PagoModelo {

    private final String referencia;
    private final String fechaPago;
    private final String codigoCliente;
    private final String cliente;
    private final String cuentaOrigen;
    private final long idEstablecimiento;
    private final String nombreEstablecimiento;
    private final String cuentaDestino;
    private final String token;
    private final BigDecimal importe;
    private final String moneda;
    private final String estado;
    private final Integer movDebito;
    private final Integer movCredito;

    public PagoModelo(String referencia, String fechaPago, String codigoCliente, String cliente,
            String cuentaOrigen, long idEstablecimiento, String nombreEstablecimiento, String cuentaDestino,
            String token, BigDecimal importe, String moneda, String estado, Integer movDebito,
            Integer movCredito) {
        this.referencia = referencia;
        this.fechaPago = fechaPago;
        this.codigoCliente = codigoCliente;
        this.cliente = cliente;
        this.cuentaOrigen = cuentaOrigen;
        this.idEstablecimiento = idEstablecimiento;
        this.nombreEstablecimiento = nombreEstablecimiento;
        this.cuentaDestino = cuentaDestino;
        this.token = token;
        this.importe = importe;
        this.moneda = moneda;
        this.estado = estado;
        this.movDebito = movDebito;
        this.movCredito = movCredito;
    }

    public String getReferencia() {
        return referencia;
    }

    public String getFechaPago() {
        return fechaPago;
    }

    public String getCodigoCliente() {
        return codigoCliente;
    }

    public String getCliente() {
        return cliente;
    }

    public String getCuentaOrigen() {
        return cuentaOrigen;
    }

    public long getIdEstablecimiento() {
        return idEstablecimiento;
    }

    public String getNombreEstablecimiento() {
        return nombreEstablecimiento;
    }

    public String getCuentaDestino() {
        return cuentaDestino;
    }

    public String getToken() {
        return token;
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public String getMoneda() {
        return moneda;
    }

    public String getEstado() {
        return estado;
    }

    public Integer getMovDebito() {
        return movDebito;
    }

    public Integer getMovCredito() {
        return movCredito;
    }
}
