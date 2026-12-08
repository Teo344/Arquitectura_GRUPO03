package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.util.List;

/**
 * Rutas hasta una agencia calculadas por el servidor con OSRM (RF-12): alternativas, la más rápida, la más corta,
 * el origen y, en cada alternativa, la línea que se dibuja en el mapa y los pasos.
 */
public record RutaModelo(AgenciaModelo agencia, BigDecimal latitudOrigen, BigDecimal longitudOrigen,
        List<Alternativa> alternativas, int indiceMasRapida, int indiceMasCorta, String proveedor) {

    /** distancia en metros, duración en segundos, puntos de la línea y pasos. */
    public record Alternativa(double distanciaMetros, double duracionSegundos, List<Punto> puntos, List<Paso> pasos) {
    }

    public record Punto(double latitud, double longitud) {
    }

    public record Paso(String instruccion, double distanciaMetros) {
    }
}
