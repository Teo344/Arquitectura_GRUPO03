package ec.edu.monster.controlador;

import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.PagosQRVista;

/**
 * Mis pagos QR: historial de los pagos con QR del cliente y el comprobante electrónico de cada uno.
 *
 * @author Antonio Revilla
 */
public class PagoQRControlador extends ControladorBase {

    private final PagosQRVista vista;
    private final ClienteRESTTicketPremium clienteRest;

    public PagoQRControlador(PagosQRVista vista, ClienteRESTTicketPremium clienteRest) {
        this.vista = vista;
        this.clienteRest = clienteRest;
    }

    public void cargar() {
        llamar(vista, clienteRest::misPagosQR, vista::mostrarPagos);
    }

    public void ver(String referencia) {
        llamar(vista, () -> clienteRest.consultarComprobanteQR(referencia), vista::mostrarComprobante);
    }
}
