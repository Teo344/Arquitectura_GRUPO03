package ec.edu.monster.modelo;

/**
 * Indicación de navegación de una ruta.
 *
 * @author Antonio Revilla
 */
public class PasoRutaModelo {

    private final String instruccion;
    private final double distanciaMetros;

    public PasoRutaModelo(String instruccion, double distanciaMetros) {
        this.instruccion = instruccion;
        this.distanciaMetros = distanciaMetros;
    }

    public String getInstruccion() {
        return instruccion;
    }

    public double getDistanciaMetros() {
        return distanciaMetros;
    }
}
