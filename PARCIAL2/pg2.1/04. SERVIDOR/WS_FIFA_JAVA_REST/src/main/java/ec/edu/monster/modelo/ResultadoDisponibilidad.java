package ec.edu.monster.modelo;

/**
 * Resultado de decrementar o reintegrar: la localidad con su nueva disponibilidad. "repetida" indica
 * que la referencia ya se había procesado y no se volvió a mover nada.
 *
 * @author carlo
 */
public record ResultadoDisponibilidad(LocalidadPartido localidad, String referencia, int cantidad, boolean repetida) {
}
