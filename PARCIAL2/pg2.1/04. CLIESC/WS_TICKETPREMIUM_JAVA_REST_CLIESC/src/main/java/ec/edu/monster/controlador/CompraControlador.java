package ec.edu.monster.controlador;

import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.ComprasVista;

/**
 * Mis Compras: facturas del cliente y el detalle de una factura (boletos, totales y tabla de amortización).
 *
 * @author Antonio Revilla
 */
public class CompraControlador extends ControladorBase {

    private final ComprasVista vista;
    private final ClienteRESTTicketPremium clienteRest;

    public CompraControlador(ComprasVista vista, ClienteRESTTicketPremium clienteRest) {
        this.vista = vista;
        this.clienteRest = clienteRest;
    }

    public void cargar() {
        llamar(vista, clienteRest::misCompras, vista::mostrarFacturas);
    }

    public void ver(String numero) {
        llamar(vista, () -> clienteRest.consultarFactura(numero, null), vista::mostrarFactura);
    }
}
