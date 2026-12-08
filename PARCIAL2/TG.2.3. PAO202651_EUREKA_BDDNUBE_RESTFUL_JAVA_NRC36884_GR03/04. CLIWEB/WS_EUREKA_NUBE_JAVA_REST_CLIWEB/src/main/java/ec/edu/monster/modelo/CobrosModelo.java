package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.util.List;

/**
 * Cobros recibidos (RF-19): cantidad y total de los pagos completados, totales por comercio y el
 * detalle de los pagos. El cajero ve todos los comercios; el cliente, solo los suyos.
 */
public class CobrosModelo {

    private final int cantidad;
    private final BigDecimal total;
    private final List<EstablecimientoModelo> establecimientos;
    private final List<PagoModelo> pagos;

    public CobrosModelo(int cantidad, BigDecimal total, List<EstablecimientoModelo> establecimientos,
            List<PagoModelo> pagos) {
        this.cantidad = cantidad;
        this.total = total;
        this.establecimientos = establecimientos;
        this.pagos = pagos;
    }

    public int getCantidad() {
        return cantidad;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public List<EstablecimientoModelo> getEstablecimientos() {
        return establecimientos;
    }

    public List<PagoModelo> getPagos() {
        return pagos;
    }
}
