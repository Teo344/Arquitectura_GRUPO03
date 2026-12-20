package ec.edu.monster.modelo;

/**
 * Cliente de TicketPremium (sin la clave). fechaNacimiento: AAAA-MM-DD.
 *
 * @author Antonio Revilla
 */
public class ClienteModelo {

    private final String cedula;
    private final String nombre;
    private final String apellido;
    private final String fechaNacimiento;
    private final String genero;
    private final String telefono;
    private final String email;
    private final String rol;
    private final String estado;

    public ClienteModelo(String cedula, String nombre, String apellido, String fechaNacimiento, String genero,
            String telefono, String email, String rol, String estado) {
        this.cedula = cedula;
        this.nombre = nombre;
        this.apellido = apellido;
        this.fechaNacimiento = fechaNacimiento;
        this.genero = genero;
        this.telefono = telefono;
        this.email = email;
        this.rol = rol;
        this.estado = estado;
    }

    public String getCedula() {
        return cedula;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public String getFechaNacimiento() {
        return fechaNacimiento;
    }

    public String getGenero() {
        return genero;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getEmail() {
        return email;
    }

    public String getRol() {
        return rol;
    }

    public String getEstado() {
        return estado;
    }

    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }
}
