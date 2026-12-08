package ec.edu.monster.modelo;

import java.util.List;

/** Una de las rutas posibles hasta la agencia: distancia (m), duración (s), la línea y los pasos. */
public class AlternativaModelo {

    private final double distanciaMetros;
    private final double duracionSegundos;
    private final List<PuntoModelo> puntos;
    private final List<PasoModelo> pasos;

    public AlternativaModelo(double distanciaMetros, double duracionSegundos, List<PuntoModelo> puntos,
            List<PasoModelo> pasos) {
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

    public List<PuntoModelo> getPuntos() {
        return puntos;
    }

    public List<PasoModelo> getPasos() {
        return pasos;
    }
}
