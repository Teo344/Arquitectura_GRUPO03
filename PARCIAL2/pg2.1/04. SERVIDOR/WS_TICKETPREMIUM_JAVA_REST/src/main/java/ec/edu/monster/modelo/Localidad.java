package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Fila de Localidades (palcos y tribunas de un estadio).
 *
 * @author carlo
 */
public record Localidad(String codigo, String descripcion, int capacidad, BigDecimal precioBase, String estadioCodigo) {

    /** Código de la localidad en la Federación: L-{partido}-{último número de la localidad}. */
    public static String codigoFifa(String partido, String localidad) {
        return "L-" + partido + "-" + localidad.substring(localidad.lastIndexOf('-') + 1);
    }
}
