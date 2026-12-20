package ec.edu.monster.vista;

import java.math.BigDecimal;
import java.util.List;

/**
 * Factura; detalles, credito y conversion solo al consultar una.
 *
 * @author carlo
 */
public class FacturaDto {

    public String numero;
    public String fecha;
    public String clienteCedula;
    public String cliente;
    public String formaPago;
    public String estado;
    public BigDecimal subtotal;
    public BigDecimal descuento;
    public BigDecimal iva;
    public BigDecimal total;
    public String vendedorCedula;
    public Integer plazoMeses;
    public Integer asientos;
    public List<DetalleDto> detalles;
    public CreditoFacturaDto credito;
    public QrFacturaDto qr;
    public ConversionDto conversion;
    public String aviso;
}
