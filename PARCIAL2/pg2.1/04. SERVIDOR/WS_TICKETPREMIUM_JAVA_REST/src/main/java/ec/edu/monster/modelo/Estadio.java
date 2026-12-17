package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Fila de Estadios con el nombre de su país. La ubicación puede faltar.
 *
 * @author carlo
 */
public record Estadio(String codigo, String nombre, String ciudad, int capacidadTotal, String paisCodigo, String pais,
        BigDecimal latitud, BigDecimal longitud) {

    public boolean tieneUbicacion() {
        return latitud != null && longitud != null;
    }
}
