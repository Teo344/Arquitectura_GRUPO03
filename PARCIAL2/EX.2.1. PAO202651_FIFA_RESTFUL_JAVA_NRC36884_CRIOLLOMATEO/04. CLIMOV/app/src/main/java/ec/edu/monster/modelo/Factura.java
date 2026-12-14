package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.util.List;

/**
 * Factura de boletos: EMITIDA, PENDIENTE (espera el pago con QR) o ANULADA.
 *
 * @author Mateo Criollo
 */
public record Factura(String numero, String fecha, BigDecimal subtotal, BigDecimal descuento, BigDecimal iva,
        BigDecimal total, String metodoPago, String estado, Integer plazoMeses, Integer creditoCodigo, String tokenQr,
        String clienteCedula, String clienteNombre, List<DetalleFactura> detalles) {
}
