package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.util.List;

/**
 * Pantalla de pago: el carrito y sus totales con IVA. Con CREDITO, si es sujeto de crédito, el
 * monto máximo y la tabla de amortización simulada; si no, los motivos del banco. conversion: el
 * total en la moneda elegida.
 *
 * @author Antonio Revilla
 */
public class CotizacionModelo {

    private final List<ItemCarritoModelo> items;
    private final String cedulaCliente;
    private final String cliente;
    private final String formaPago;
    private final BigDecimal subtotal;
    private final BigDecimal descuento;
    private final BigDecimal iva;
    private final BigDecimal total;
    private final Integer numCuotas;
    private final Boolean sujetoCredito;
    private final boolean creditoAlcanza;
    private final String motivos;
    private final BigDecimal montoMaximo;
    private final List<CuotaModelo> cuotas;
    private final ConversionModelo conversion;

    public CotizacionModelo(List<ItemCarritoModelo> items, String cedulaCliente, String cliente, String formaPago,
            BigDecimal subtotal, BigDecimal descuento, BigDecimal iva, BigDecimal total, Integer numCuotas,
            Boolean sujetoCredito, boolean creditoAlcanza, String motivos, BigDecimal montoMaximo,
            List<CuotaModelo> cuotas, ConversionModelo conversion) {
        this.items = items == null ? List.of() : List.copyOf(items);
        this.cedulaCliente = cedulaCliente;
        this.cliente = cliente;
        this.formaPago = formaPago;
        this.subtotal = subtotal;
        this.descuento = descuento;
        this.iva = iva;
        this.total = total;
        this.numCuotas = numCuotas;
        this.sujetoCredito = sujetoCredito;
        this.creditoAlcanza = creditoAlcanza;
        this.motivos = motivos;
        this.montoMaximo = montoMaximo;
        this.cuotas = cuotas == null ? List.of() : List.copyOf(cuotas);
        this.conversion = conversion;
    }

    public List<ItemCarritoModelo> getItems() {
        return items;
    }

    public String getCedulaCliente() {
        return cedulaCliente;
    }

    public String getCliente() {
        return cliente;
    }

    public String getFormaPago() {
        return formaPago;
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

    public Integer getNumCuotas() {
        return numCuotas;
    }

    public Boolean getSujetoCredito() {
        return sujetoCredito;
    }

    public boolean isCreditoAlcanza() {
        return creditoAlcanza;
    }

    public String getMotivos() {
        return motivos;
    }

    public BigDecimal getMontoMaximo() {
        return montoMaximo;
    }

    public List<CuotaModelo> getCuotas() {
        return cuotas;
    }

    public ConversionModelo getConversion() {
        return conversion;
    }

    public boolean isCredito() {
        return "CREDITO".equals(formaPago);
    }

    public boolean isQr() {
        return "QR".equals(formaPago);
    }

    /** Con CREDITO: es sujeto de crédito y el total cabe en su monto máximo. */
    public boolean isCreditoAprobable() {
        return isCredito() && Boolean.TRUE.equals(sujetoCredito) && creditoAlcanza;
    }

    /** Se puede comprar: efectivo y QR siempre; crédito solo si es aprobable. */
    public boolean isPagable() {
        return !isCredito() || isCreditoAprobable();
    }
}
