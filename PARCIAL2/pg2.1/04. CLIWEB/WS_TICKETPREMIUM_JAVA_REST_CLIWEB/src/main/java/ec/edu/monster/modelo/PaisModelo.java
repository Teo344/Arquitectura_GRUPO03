package ec.edu.monster.modelo;

/**
 * País del catálogo.
 *
 * @author Antonio Revilla
 */
public class PaisModelo {

    private final String codigo;
    private final String nombre;
    private final String continente;

    public PaisModelo(String codigo, String nombre, String continente) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.continente = continente;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getContinente() {
        return continente;
    }
}
