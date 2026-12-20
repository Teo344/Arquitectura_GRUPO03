package ec.edu.monster.controlador;

import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.PlanoAdminVista;

/**
 * Plantilla del estadio (mashup): asientos vendidos, reservados y libres de un partido; el plano detallado trae la
 * factura, el cliente y quién se sienta en cada vendido.
 *
 * @author Antonio Revilla
 */
public class PlanoControlador extends ControladorBase {

    private final PlanoAdminVista vista;
    private final ClienteRESTTicketPremium clienteRest;

    public PlanoControlador(PlanoAdminVista vista, ClienteRESTTicketPremium clienteRest) {
        this.vista = vista;
        this.clienteRest = clienteRest;
    }

    public void cargarPartidos() {
        llamar(vista, clienteRest::listarPartidosCatalogo, vista::mostrarPartidos);
    }

    public void plano(String partido) {
        llamar(vista, () -> clienteRest.consultarPlano(partido), vista::mostrarPlano);
    }

    public void verFactura(String numero) {
        llamar(vista, () -> clienteRest.consultarFactura(numero, null), vista::abrirFactura);
    }
}
