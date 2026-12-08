package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.util.List;

/** Comercio que cobra con QR (RF-13, RF-15, RF-19). codigos: sus QR; cobros y totalCobrado solo en cobros recibidos. */
public record EstablecimientoModelo(long id, String nombre, String ruc, String direccion, String cuentaReceptora,
        String moneda, String estado, List<CodigoQRModelo> codigos, Integer cobros, BigDecimal totalCobrado) {
}
