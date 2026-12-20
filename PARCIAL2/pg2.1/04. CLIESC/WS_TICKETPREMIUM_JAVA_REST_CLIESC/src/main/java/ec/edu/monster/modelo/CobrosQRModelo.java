package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.util.List;

/**
 * Cobros con QR que recibió TicketPremium: cantidad y total de los completados, pendientes, y cada pago.
 *
 * @author Antonio Revilla
 */
public class CobrosQRModelo {

    private final int cantidad;
    private final int pendientes;
    private final BigDecimal total;
    private final List<PagoQRModelo> pagos;

    public CobrosQRModelo(int cantidad, int pendientes, BigDecimal total, List<PagoQRModelo> pagos) {
        this.cantidad = cantidad;
        this.pendientes = pendientes;
        this.total = total;
        this.pagos = pagos == null ? List.of() : List.copyOf(pagos);
    }

    public int getCantidad() {
        return cantidad;
    }

    public int getPendientes() {
        return pendientes;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public List<PagoQRModelo> getPagos() {
        return pagos;
    }
}
