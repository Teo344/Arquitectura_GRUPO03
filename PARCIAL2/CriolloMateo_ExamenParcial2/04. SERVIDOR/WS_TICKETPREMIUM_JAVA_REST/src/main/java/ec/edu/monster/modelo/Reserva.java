package ec.edu.monster.modelo;

import java.time.LocalDateTime;

/**
 * Asiento reservado por el cliente (su carrito), con los segundos que le
 * quedan antes de volver a quedar libre.
 *
 * @author Mateo Criollo
 */
public record Reserva(String asientoCodigo, String partidoCodigo, String partido, LocalDateTime fechaHora,
        String localidad, String fila, int numero, long segundosRestantes) {
}
