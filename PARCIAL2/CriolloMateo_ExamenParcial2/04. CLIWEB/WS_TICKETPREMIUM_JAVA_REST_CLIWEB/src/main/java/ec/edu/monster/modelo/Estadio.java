package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Estadio con coordenadas, para el mapa de estadios (OpenStreetMap).
 *
 * @author Mateo Criollo
 */
public record Estadio(String codigo, String nombre, String ciudad, int capacidadTotal, String paisCodigo,
        BigDecimal latitud, BigDecimal longitud) {
}
