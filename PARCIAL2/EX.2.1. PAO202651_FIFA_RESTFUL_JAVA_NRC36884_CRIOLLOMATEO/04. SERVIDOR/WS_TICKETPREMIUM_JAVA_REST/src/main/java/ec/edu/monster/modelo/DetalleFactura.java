package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Un boleto de la factura: partido, localidad, asiento, precio y quién se
 * sienta ahí.
 *
 * @author Mateo Criollo
 */
public record DetalleFactura(String asientoCodigo, String partidoCodigo, String partido, LocalDateTime fechaHora,
        String localidad, String fila, int numero, BigDecimal precioUnitario, String nombreOcupante) {
}
