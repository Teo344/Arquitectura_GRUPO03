package ec.edu.monster.modelo;


/**
 * Asiento del mapa del estadio: LIBRE, RESERVADO o VENDIDO. Factura, cliente y ocupante
 * solo llegan a un ADMIN; propio marca los del cliente que consulta.
 *
 * @author Mateo Criollo
 */
public record AsientoMapa(String codigo, String localidadCodigo, String localidad, String fila, int numero,
        String estado, boolean propio, String factura, String cliente, String ocupante) {

    public boolean libre() {
        return "LIBRE".equals(estado);
    }

    /** Localidad de la Federación del asiento: AS-L-PAR-001-3-B7 es de L-PAR-001-3. */
    public String localidadFifa() {
        return codigo.substring(3, codigo.lastIndexOf('-'));
    }
}
