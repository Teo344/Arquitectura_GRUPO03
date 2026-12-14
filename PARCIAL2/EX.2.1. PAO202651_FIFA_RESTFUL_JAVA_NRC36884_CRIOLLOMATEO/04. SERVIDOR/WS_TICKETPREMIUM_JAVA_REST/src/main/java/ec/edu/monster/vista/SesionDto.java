package ec.edu.monster.vista;

import java.time.Instant;

/**
 * Respuesta del inicio de sesión: el token va en "Authorization: Bearer".
 *
 * @author Mateo Criollo
 */
public record SesionDto(String token, Instant expiraEn, String cedula, String nombre, String rol) {
}
