package ec.edu.monster.modelo;

import java.time.LocalDate;
import java.time.Period;

/**
 * Cliente del banco (tabla Clientes).
 *
 * @author Mateo Criollo
 */
public record Cliente(String id, String cedula, String nombre, String apellido, LocalDate fechaNacimiento,
        String genero, String estado) {

    public boolean activo() {
        return "ACTIVO".equals(estado);
    }

    public int edad(LocalDate hoy) {
        return Period.between(fechaNacimiento, hoy).getYears();
    }

    public String nombreCompleto() {
        return nombre + " " + apellido;
    }
}
