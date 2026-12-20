package ec.edu.monster.modelo;

import java.io.Serializable;

/**
 * Persona que se sentará en un asiento: nombre y cédula. El servidor no permite que la misma cédula
 * ocupe dos asientos a la misma hora (FAC-007).
 *
 * @author Antonio Revilla
 */
public class AsistenteModelo implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String nombre;
    private final String cedula;

    public AsistenteModelo(String nombre, String cedula) {
        this.nombre = nombre;
        this.cedula = cedula;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCedula() {
        return cedula;
    }

    public boolean isCompleto() {
        return nombre != null && !nombre.isBlank() && cedula != null && !cedula.isBlank();
    }

    /** La cédula tiene de 10 a 13 dígitos, como la exige el servidor. */
    public boolean isCedulaValida() {
        return cedula != null && cedula.matches("[0-9]{10,13}");
    }

    @Override
    public String toString() {
        return nombre + " (" + cedula + ")";
    }
}
