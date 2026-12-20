package ec.edu.monster.modelo;

/**
 * Boletos de una localidad de la Federación que pidió una compra todavía sin factura.
 *
 * @author carlo
 */
public record CompraEnCurso(String numero, String localidadFifa, int cantidad) {
}
