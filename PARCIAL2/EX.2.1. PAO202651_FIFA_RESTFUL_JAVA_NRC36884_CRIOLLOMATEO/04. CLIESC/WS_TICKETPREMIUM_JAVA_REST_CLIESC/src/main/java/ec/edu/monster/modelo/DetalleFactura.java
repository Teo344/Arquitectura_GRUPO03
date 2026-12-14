package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Un boleto de la factura y quién se sienta en él.
 *
 * @author Mateo Criollo
 */
public record DetalleFactura(String asientoCodigo, String partidoCodigo, String partido, String fechaHora,
        String localidad, String fila, int numero, BigDecimal precioUnitario, String nombreOcupante) {
}
