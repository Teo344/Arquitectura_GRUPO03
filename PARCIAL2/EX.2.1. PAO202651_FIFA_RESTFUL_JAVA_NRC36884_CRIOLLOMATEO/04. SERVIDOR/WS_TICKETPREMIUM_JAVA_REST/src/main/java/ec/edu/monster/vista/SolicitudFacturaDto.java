package ec.edu.monster.vista;

import java.util.List;

/**
 * Cuerpo de POST /facturas y /facturas/cotizacion: forma de pago (EFECTIVO,
 * CREDITO o QR), plazo si es a crédito, y los boletos. Pueden ser de varios
 * partidos y varias localidades por partido; cada uno puede llevar el nombre
 * de quien se sentará (por defecto, el comprador).
 *
 * @author Mateo Criollo
 */
public class SolicitudFacturaDto {

    public String metodoPago;
    public Integer plazoMeses;
    public List<Item> items;

    public static class Item {

        public String asiento;
        public String ocupante;
    }
}
