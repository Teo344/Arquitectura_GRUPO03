package ec.edu.monster.modelo;

import java.time.LocalDate;

/**
 * Cliente (o administrador) de TicketPremium. clave solo llega al crear o
 * cambiar la clave; al leer va null y JSON-B la omite, así el hash nunca sale
 * del servidor.
 *
 * @author Mateo Criollo
 */
public record Cliente(String cedula, String nombre, String apellido, LocalDate fechaNacimiento, String genero,
        String telefono, String email, String rol, String clave) {

    public String nombreCompleto() {
        return nombre + " " + apellido;
    }

    public Cliente conClave(String nueva) {
        return new Cliente(cedula, nombre, apellido, fechaNacimiento, genero, telefono, email, rol, nueva);
    }
}
