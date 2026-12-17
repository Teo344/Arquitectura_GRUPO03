package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Asiento reservado en el carrito, con el precio de la Federación y la hora en que vence.
 *
 * @author carlo
 */
public record ItemCarrito(Asiento asiento, Partido partido, BigDecimal precio, LocalDateTime venceEn) {

    public ItemCarrito conPrecio(BigDecimal nuevo) {
        return new ItemCarrito(asiento, partido, nuevo, venceEn);
    }
}
