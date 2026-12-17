package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Fila del reporte de ventas: asientos y recaudación de una localidad.
 *
 * @author carlo
 */
public record VentaLocalidad(String localidad, String descripcion, int asientos, int vendidos, int reservados, BigDecimal recaudado) {
}
