package ec.edu.monster.vista;

import jakarta.json.bind.annotation.JsonbPropertyOrder;

/**
 * Punto de la línea de una ruta.
 *
 * @author carlo
 */
@JsonbPropertyOrder({"latitud", "longitud"})
public class PuntoDto {

    public double latitud;
    public double longitud;
}
