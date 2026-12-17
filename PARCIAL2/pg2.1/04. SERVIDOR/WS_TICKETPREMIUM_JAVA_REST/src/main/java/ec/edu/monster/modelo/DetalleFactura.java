package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Asiento vendido en una factura, con su ocupante.
 *
 * @author carlo
 */
public record DetalleFactura(String asientoCodigo, String localidadCodigo, String fila, int numero, String partidoCodigo,
        String partido, LocalDateTime fechaPartido, String estadio, String localidad, BigDecimal precioUnitario,
        String ocupanteNombre, String ocupanteCedula) {

    public String localidadFifa() {
        return Localidad.codigoFifa(partidoCodigo, localidadCodigo);
    }
}
