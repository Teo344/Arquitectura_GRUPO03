package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * LOCALIDAD_PARTIDO del enunciado: disponibilidad y precio de una localidad
 * en un partido.
 *
 * @author Mateo Criollo
 */
public record Localidad(String codigo, String descripcion, String partidoCodigo, int capacidad,
        int disponibilidad, BigDecimal precio) {
}
