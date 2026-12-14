package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Cobro con QR del Core: estado PENDIENTE, PAGADO o EXPIRADO.
 *
 * @author Mateo Criollo
 */
public record CobroQr(String token, String establecimiento, String nombreEstablecimiento, String referencia,
        BigDecimal monto, String estado, LocalDateTime fechaCreacion, LocalDateTime fechaExpiracion,
        String cuentaOrigen, LocalDateTime fechaPago) {
}
