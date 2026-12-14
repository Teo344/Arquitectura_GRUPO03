package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Factura de venta de boletos. Estado: EMITIDA, PENDIENTE (espera el pago con
 * QR) o ANULADA (el QR venció). detalles va vacío en los listados.
 *
 * @author Mateo Criollo
 */
public record Factura(String numero, LocalDateTime fecha, BigDecimal subtotal, BigDecimal descuento, BigDecimal iva,
        BigDecimal total, String metodoPago, String estado, Integer plazoMeses, Integer creditoCodigo,
        String tokenQr, String clienteCedula, String clienteNombre, List<DetalleFactura> detalles) {
}
