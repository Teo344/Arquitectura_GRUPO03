package ec.edu.monster.modelo;

/**
 * Cliente del core bancario (tabla Clientes). El id es el UNIQUEIDENTIFIER como texto.
 *
 * @author carlo
 */
public record Cliente(String id, String cedula, String nombre, String apellido, String genero, String estado) {

    public String nombreCompleto() {
        return nombre + " " + apellido;
    }
}
