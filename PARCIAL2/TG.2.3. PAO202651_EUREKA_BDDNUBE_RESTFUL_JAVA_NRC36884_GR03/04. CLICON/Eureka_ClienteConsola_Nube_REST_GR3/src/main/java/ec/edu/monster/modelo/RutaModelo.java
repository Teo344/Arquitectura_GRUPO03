package ec.edu.monster.modelo;

import java.util.List;

/** Rutas hasta una agencia calculadas por el servidor (RF-12): alternativas, la más rápida, la más corta y los pasos. */
public record RutaModelo(AgenciaModelo agencia, List<Alternativa> alternativas, int indiceMasRapida,
        int indiceMasCorta, String proveedor) {

    /** distancia en metros, duración en segundos, cantidad de puntos de la línea y los pasos. */
    public record Alternativa(double distanciaMetros, double duracionSegundos, int puntos, List<Paso> pasos) {
    }

    public record Paso(String instruccion, double distanciaMetros) {
    }
}
