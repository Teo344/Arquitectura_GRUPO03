package ec.edu.monster.modelo;

import java.util.List;

/**
 * Alternativa de ruta en auto: distancia, duración, trazo [latitud, longitud] y pasos.
 *
 * @author Antonio Revilla
 */
public class AlternativaRutaModelo {

    private final double distanciaMetros;
    private final double duracionSegundos;
    private final List<double[]> puntos;
    private final List<PasoRutaModelo> pasos;

    public AlternativaRutaModelo(double distanciaMetros, double duracionSegundos, List<double[]> puntos, List<PasoRutaModelo> pasos) {
        this.distanciaMetros = distanciaMetros;
        this.duracionSegundos = duracionSegundos;
        this.puntos = puntos;
        this.pasos = pasos;
    }

    public double getDistanciaMetros() {
        return distanciaMetros;
    }

    public double getDuracionSegundos() {
        return duracionSegundos;
    }

    public List<double[]> getPuntos() {
        return puntos;
    }

    public List<PasoRutaModelo> getPasos() {
        return pasos;
    }
}
