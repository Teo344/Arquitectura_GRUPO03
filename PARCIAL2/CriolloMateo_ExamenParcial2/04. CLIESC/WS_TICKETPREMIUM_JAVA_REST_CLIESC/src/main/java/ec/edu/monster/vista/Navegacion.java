package ec.edu.monster.vista;

/**
 * Cambio de página dentro de la ventana principal (como los enlaces del web).
 *
 * @author Mateo Criollo
 */
public interface Navegacion {

    /** inicio, partidos, compras, carrito, admin o reporte. */
    void ir(String seccion);

    /** Selección de asientos de un partido. */
    void asientos(String partido);

    /** Detalle de una factura. */
    void factura(String numero);
}
