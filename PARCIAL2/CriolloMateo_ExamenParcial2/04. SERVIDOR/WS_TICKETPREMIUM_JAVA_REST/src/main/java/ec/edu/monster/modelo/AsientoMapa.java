package ec.edu.monster.modelo;

/**
 * Un asiento en el mapa del estadio: LIBRE, RESERVADO o VENDIDO. Factura,
 * cliente y ocupante solo se llenan para un ADMIN; propio marca los asientos
 * del cliente que consulta.
 *
 * @author Mateo Criollo
 */
public record AsientoMapa(String codigo, String localidadCodigo, String localidad, String fila, int numero,
        String estado, boolean propio, String factura, String cliente, String ocupante) {
}
