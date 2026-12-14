package ec.edu.monster.modelo;

/**
 * Reglas 2 y 4 tal como las calcula la base de datos. La regla 1 (ser cliente
 * activo) y la 3 (hombre menor de 25) se evalúan con el {@link Cliente}.
 *
 * @author Mateo Criollo
 */
public record ReglasCredito(boolean depositoUltimoMes, boolean creditoActivo) {
}
