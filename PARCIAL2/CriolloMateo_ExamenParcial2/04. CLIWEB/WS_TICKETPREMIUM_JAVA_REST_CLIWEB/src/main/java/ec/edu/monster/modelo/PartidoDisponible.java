package ec.edu.monster.modelo;


/**
 * Partido a la venta (Federación) con su estadio.
 *
 * @author Mateo Criollo
 */
public record PartidoDisponible(String codigo, String equipoLocal, String equipoVisitante, String fechaHora,
        String estadioCodigo, String estadio, String ciudad, String paisCodigo) {

    public String titulo() {
        return equipoLocal + " vs " + equipoVisitante;
    }
}
