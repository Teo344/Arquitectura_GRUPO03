package ec.edu.monster.controlador;

import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.VentasVista;

/**
 * Administración: Resumen de Ventas de un Partido y las facturas emitidas.
 *
 * @author Antonio Revilla
 */
public class VentasControlador extends ControladorBase {

    private final VentasVista vista;
    private final ClienteRESTTicketPremium clienteRest;

    public VentasControlador(VentasVista vista, ClienteRESTTicketPremium clienteRest) {
        this.vista = vista;
        this.clienteRest = clienteRest;
    }

    public void cargar() {
        llamar(vista, () -> new VentasVista.Datos(clienteRest.listarPartidosCatalogo(), clienteRest.listarFacturas()),
                vista::mostrarDatos);
    }

    public void reporte(String partido) {
        llamar(vista, () -> clienteRest.resumenVentas(partido), vista::mostrarReporte);
    }

    public void verFactura(String numero) {
        llamar(vista, () -> clienteRest.consultarFactura(numero, null), vista::abrirFactura);
    }
}
