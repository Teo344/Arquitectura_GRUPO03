package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Punto de referencia (aeropuerto) para la ruta hasta un estadio.
 *
 * @author carlo
 */
public record PuntoPartida(String codigo, String estadioCodigo, String nombre, BigDecimal latitud, BigDecimal longitud) {
}
