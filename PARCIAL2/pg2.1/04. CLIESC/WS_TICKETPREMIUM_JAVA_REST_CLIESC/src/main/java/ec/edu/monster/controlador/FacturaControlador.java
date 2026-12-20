package ec.edu.monster.controlador;

import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.FacturaVista;

/**
 * Factura abierta: la vuelve a consultar con su total en la moneda elegida.
 *
 * @author Antonio Revilla
 */
public class FacturaControlador extends ControladorBase {

    private final FacturaVista vista;
    private final ClienteRESTTicketPremium clienteRest;

    public FacturaControlador(FacturaVista vista, ClienteRESTTicketPremium clienteRest) {
        this.vista = vista;
        this.clienteRest = clienteRest;
    }

    public void cargarMonedas() {
        llamar(vista, clienteRest::listarMonedas, vista::mostrarMonedas);
    }

    public void ver(String numero, String moneda) {
        llamar(vista, () -> clienteRest.consultarFactura(numero, moneda), vista::mostrarFactura);
    }
}
