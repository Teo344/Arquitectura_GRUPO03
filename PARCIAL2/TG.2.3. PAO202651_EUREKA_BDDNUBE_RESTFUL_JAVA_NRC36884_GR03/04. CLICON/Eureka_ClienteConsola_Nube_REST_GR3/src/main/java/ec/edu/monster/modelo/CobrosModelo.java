package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.util.List;

/** Cobros recibidos (RF-19): totales por establecimiento y detalle de los pagos. */
public record CobrosModelo(int cantidad, BigDecimal total, List<EstablecimientoModelo> establecimientos,
        List<PagoModelo> pagos) {
}
