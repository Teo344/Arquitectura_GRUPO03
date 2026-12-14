package ec.edu.monster.modelo;


/**
 * Asiento en el carrito, con los segundos que faltan para que vuelva a quedar libre.
 *
 * @author Mateo Criollo
 */
public record Reserva(String asientoCodigo, String partidoCodigo, String partido, String fechaHora,
        String localidad, String fila, int numero, long segundosRestantes) {
}
