package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.util.List;

/**
 * Factura con IVA. estado: PAGADA, PENDIENTE_QR (esperando el pago con el código) o ANULADA. A crédito
 * incluye el crédito del banco con su tabla de amortización; con QR, el token del cobro y, si ya se
 * pagó, su comprobante. conversion: el total en otra moneda, si se pidió.
 *
 * @author Antonio Revilla
 */
public class FacturaModelo {

    private final String numero;
    private final String fecha;
    private final String cedula;
    private final String cliente;
    private final String formaPago;
    private final String estado;
    private final BigDecimal subtotal;
    private final BigDecimal descuento;
    private final BigDecimal iva;
    private final BigDecimal total;
    private final String cedulaVendedor;
    private final Integer numCuotas;
    private final List<DetalleFacturaModelo> detalles;
    private final CreditoModelo credito;
    private final String tokenQR;
    private final String venceQR;
    private final PagoQRModelo pagoQR;
    private final ConversionModelo conversion;
    private final String aviso;

    public FacturaModelo(String numero, String fecha, String cedula, String cliente, String formaPago, String estado,
            BigDecimal subtotal, BigDecimal descuento, BigDecimal iva, BigDecimal total, String cedulaVendedor,
            Integer numCuotas, List<DetalleFacturaModelo> detalles, CreditoModelo credito, String tokenQR,
            String venceQR, PagoQRModelo pagoQR, ConversionModelo conversion, String aviso) {
        this.numero = numero;
        this.fecha = fecha;
        this.cedula = cedula;
        this.cliente = cliente;
        this.formaPago = formaPago;
        this.estado = estado;
        this.subtotal = subtotal;
        this.descuento = descuento;
        this.iva = iva;
        this.total = total;
        this.cedulaVendedor = cedulaVendedor;
        this.numCuotas = numCuotas;
        this.detalles = detalles == null ? List.of() : List.copyOf(detalles);
        this.credito = credito;
        this.tokenQR = tokenQR;
        this.venceQR = venceQR;
        this.pagoQR = pagoQR;
        this.conversion = conversion;
        this.aviso = aviso;
    }

    public String getNumero() {
        return numero;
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

    public String getFormaPago() {
        return formaPago;
    }

    public String getEstado() {
        return estado;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getDescuento() {
        return descuento;
    }

    public BigDecimal getIva() {
        return iva;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getCedulaVendedor() {
        return cedulaVendedor;
    }

    public Integer getNumCuotas() {
        return numCuotas;
    }

    public List<DetalleFacturaModelo> getDetalles() {
        return detalles;
    }

    public CreditoModelo getCredito() {
        return credito;
    }

    public String getTokenQR() {
        return tokenQR;
    }

    public String getVenceQR() {
        return venceQR;
    }

    public PagoQRModelo getPagoQR() {
        return pagoQR;
    }

    public ConversionModelo getConversion() {
        return conversion;
    }

    public String getAviso() {
        return aviso;
    }

    public boolean isConCredito() {
        return "CREDITO".equals(formaPago);
    }

    public boolean isQr() {
        return "QR".equals(formaPago);
    }

    public boolean isPagada() {
        return "PAGADA".equals(estado);
    }

    public boolean isPendiente() {
        return "PENDIENTE_QR".equals(estado);
    }

    /** Pagada, Pendiente de pago o Anulada. */
    public String getEstadoTexto() {
        return isPagada() ? "Pagada" : isPendiente() ? "Pendiente de pago" : "Anulada";
    }

    /** Crédito directo, Pago con QR o Efectivo. */
    public String getFormaPagoTexto() {
        return isConCredito() ? "Crédito directo" : isQr() ? "Pago con QR" : "Efectivo";
    }

    public List<CuotaModelo> getCuotas() {
        return credito == null ? List.of() : credito.getCuotas();
    }
}
