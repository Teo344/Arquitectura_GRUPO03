package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Localidad de un partido con su precio y asientos libres.
 *
 * @author Mateo Criollo
 */
public record LocalidadFifa(String codigo, String descripcion, String partidoCodigo, int capacidad,
        int disponibilidad, BigDecimal precio) {
}
