package ec.edu.monster.vista;

import java.util.List;

/**
 * Compra (o su simulación) de los asientos del carrito. clienteCedula solo la envía el ADMIN;
 * plazoMeses es para CREDITO; moneda agrega la conversión.
 *
 * @author carlo
 */
public class SolicitudCompraDto {

    public String clienteCedula;
    public String formaPago;
    public Integer plazoMeses;
    public List<OcupanteDto> ocupantes;
    public String moneda;
}
