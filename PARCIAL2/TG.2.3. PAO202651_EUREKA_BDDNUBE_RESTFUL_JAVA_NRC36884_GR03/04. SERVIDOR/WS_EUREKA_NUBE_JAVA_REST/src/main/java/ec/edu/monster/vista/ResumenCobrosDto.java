package ec.edu.monster.vista;

import jakarta.json.bind.annotation.JsonbPropertyOrder;
import java.math.BigDecimal;
import java.util.List;

/**
 * Cobros recibidos (RF-19): totales (pagos COMPLETADOS) y detalle, el más reciente primero.
 *
 * @author carlo
 */
@JsonbPropertyOrder({"cantidad", "total", "establecimientos", "pagos"})
public class ResumenCobrosDto {

    public int cantidad;
    public BigDecimal total;
    public List<EstablecimientoDto> establecimientos;
    public List<PagoDto> pagos;
}
