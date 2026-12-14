package ec.edu.monster.vista;

import java.util.List;

/**
 * Cuerpo de POST /localidades/{codigo}/decrementos: los asientos vendidos.
 * cantidad es opcional; si viene, debe coincidir con el número de asientos.
 *
 * @author Mateo Criollo
 */
public class SolicitudDecrementoDto {

    public Integer cantidad;
    public List<String> asientos;
}
