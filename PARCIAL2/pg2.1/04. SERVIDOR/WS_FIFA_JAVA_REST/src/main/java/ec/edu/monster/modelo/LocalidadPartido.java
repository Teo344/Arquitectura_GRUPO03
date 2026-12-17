package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Fila de LOCALIDAD_PARTIDO (punto 2 del PDF): la columna Capacidad es la DISPONIBILIDAD de boletos
 * que quedan y PrecioBase el PRECIO unitario.
 *
 * @author carlo
 */
public record LocalidadPartido(String codigo, String descripcion, String partidoCodigo, int disponibilidad,
        BigDecimal precio) {

    public LocalidadPartido conDisponibilidad(int nueva) {
        return new LocalidadPartido(codigo, descripcion, partidoCodigo, nueva, precio);
    }
}
