package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Estadio, con sus coordenadas para el mapa de estadios (mashup OpenStreetMap).
 *
 * @author Mateo Criollo
 */
public record Estadio(String codigo, String nombre, String ciudad, int capacidadTotal, String paisCodigo,
        BigDecimal latitud, BigDecimal longitud) {
}
