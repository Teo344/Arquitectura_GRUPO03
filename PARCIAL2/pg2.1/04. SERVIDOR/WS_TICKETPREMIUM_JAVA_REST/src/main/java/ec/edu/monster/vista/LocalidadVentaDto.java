package ec.edu.monster.vista;

import java.math.BigDecimal;

/**
 * Una localidad a la venta: precio y disponibilidad de la Federación, asientos de TicketPremium.
 *
 * @author carlo
 */
public class LocalidadVentaDto {

    public String codigo;
    public String codigoFifa;
    public String descripcion;
    public BigDecimal precio;
    public Integer disponibilidad;
    public int asientos;
    public int libres;
}
