package ec.edu.monster.vista;

import java.math.BigDecimal;
import java.util.List;

/**
 * Carrito con la primera hora en que vence un asiento.
 *
 * @author carlo
 */
public class CarritoDto {

    public List<ItemCarritoDto> items;
    public int cantidad;
    public BigDecimal subtotal;
    public String venceEn;
}
