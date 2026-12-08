package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.util.List;

/**
 * Rutas desde el cliente hasta una agencia (RF-12), calculadas por el servidor con OSRM.
 * indiceMasRapida / indiceMasCorta señalan una de las alternativas (menor duración / distancia).
 *
 * @author carlo
 */
public record Ruta(Agencia agencia, BigDecimal latitudOrigen, BigDecimal longitudOrigen,
        List<Alternativa> alternativas, int indiceMasRapida, int indiceMasCorta, String proveedor) {

    /** Una alternativa: distancia en metros, duración en segundos, la línea y los pasos. */
    public record Alternativa(double distanciaMetros, double duracionSegundos, List<Punto> puntos,
            List<Paso> pasos) {
    }

    /** Punto de la línea de la ruta (latitud, longitud). */
    public record Punto(double latitud, double longitud) {
    }

    /** Instrucción en español ("Gira a la izquierda en Av. Amazonas") y su distancia en metros. */
    public record Paso(String instruccion, double distanciaMetros) {
    }
}
