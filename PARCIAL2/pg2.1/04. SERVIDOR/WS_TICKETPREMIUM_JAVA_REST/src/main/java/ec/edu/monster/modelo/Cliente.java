package ec.edu.monster.modelo;

import java.time.LocalDate;

/**
 * Fila de Clientes: compradores y administradores.
 *
 * @author carlo
 */
public record Cliente(String cedula, String nombre, String apellido, LocalDate fechaNacimiento, String genero, String telefono,
        String email, String passwordHash, String rol, String estado) {

    public static final String ACTIVO = "ACTIVO";
    public static final String INACTIVO = "INACTIVO";

    /** Un cliente INACTIVO no puede iniciar sesión; sus compras se conservan. */
    public boolean activo() {
        return ACTIVO.equals(estado);
    }

    public String nombreCompleto() {
        return (nombre + " " + apellido).strip();
    }
}
