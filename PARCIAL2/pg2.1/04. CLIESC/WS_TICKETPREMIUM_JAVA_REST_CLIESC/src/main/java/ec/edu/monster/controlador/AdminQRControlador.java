package ec.edu.monster.controlador;

import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.AdminQRVista;

/**
 * Administración de los pagos con QR: dashboard de los cobros de TicketPremium.
 *
 * @author Antonio Revilla
 */
public class AdminQRControlador extends ControladorBase {

    private final AdminQRVista vista;
    private final ClienteRESTTicketPremium clienteRest;

    public AdminQRControlador(AdminQRVista vista, ClienteRESTTicketPremium clienteRest) {
        this.vista = vista;
        this.clienteRest = clienteRest;
    }

    public void cargar() {
        llamar(vista, clienteRest::cobrosQR, vista::mostrarCobros);
    }
}
