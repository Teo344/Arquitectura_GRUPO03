package ec.edu.monster.modelo;

/** Punto (latitud, longitud) de la línea de una ruta, para dibujarla en el mapa. */
public class PuntoModelo {

    private final double latitud;
    private final double longitud;

    public PuntoModelo(double latitud, double longitud) {
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public double getLatitud() {
        return latitud;
    }

    public double getLongitud() {
        return longitud;
    }
}
