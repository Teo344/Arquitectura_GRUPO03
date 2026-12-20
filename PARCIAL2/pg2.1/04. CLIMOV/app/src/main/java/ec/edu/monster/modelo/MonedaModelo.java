package ec.edu.monster.modelo;

/**
 * Moneda del conversor (código ISO 4217, nombre y símbolo).
 *
 * @author Antonio Revilla
 */
public class MonedaModelo {

    private final String codigo;
    private final String nombre;
    private final String simbolo;

    public MonedaModelo(String codigo, String nombre, String simbolo) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.simbolo = simbolo;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getSimbolo() {
        return simbolo;
    }
}
