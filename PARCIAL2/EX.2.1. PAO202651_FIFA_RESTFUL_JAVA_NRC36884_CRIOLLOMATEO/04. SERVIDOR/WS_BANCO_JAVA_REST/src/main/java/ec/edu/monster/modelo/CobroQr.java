package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Cobro con QR dinámico (un QR por compra). El QR solo contiene el token; el
 * monto y el comercio se leen del banco, así no se pueden alterar en la imagen.
 *
 * @author Mateo Criollo
 */
public record CobroQr(String token, String establecimiento, String nombreEstablecimiento, String referencia,
        BigDecimal monto, String estado, LocalDateTime fechaCreacion, LocalDateTime fechaExpiracion,
        String cuentaOrigen, LocalDateTime fechaPago) {
}
