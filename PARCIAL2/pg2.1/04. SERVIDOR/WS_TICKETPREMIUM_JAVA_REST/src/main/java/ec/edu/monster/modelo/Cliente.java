package ec.edu.monster.modelo;

import java.time.LocalDate;

/**
 * Fila de Clientes: compradores y administradores.
 *
 * @author carlo
 */
public record Cliente(String cedula, String nombre, String apellido, LocalDate fechaNacimiento, String genero, String telefono,
        String email, String passwordHash, String rol) {

    public String nombreCompleto() {
        return (nombre + " " + apellido).strip();
    }
}
