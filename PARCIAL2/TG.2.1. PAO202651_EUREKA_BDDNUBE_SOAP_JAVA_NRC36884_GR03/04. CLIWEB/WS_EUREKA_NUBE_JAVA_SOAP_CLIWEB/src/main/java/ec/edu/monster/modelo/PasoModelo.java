package ec.edu.monster.modelo;

/** Paso de una ruta: instrucción en español y distancia en metros. */
public class PasoModelo {

    private final String instruccion;
    private final double distanciaMetros;

    public PasoModelo(String instruccion, double distanciaMetros) {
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
