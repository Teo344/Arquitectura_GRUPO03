package ec.edu.monster.controlador;

import ec.edu.monster.modelo.AsistenteModelo;
import ec.edu.monster.modelo.FacturaModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.PagoVista;
import java.util.Map;

/**
 * Pago: totales según la forma de pago, evaluación del crédito y registro de la compra. Con QR la factura queda
 * pendiente y se pasa al código para pagarla.
 *
 * @author Antonio Revilla
 */
public class PagoControlador extends ControladorBase {

    private final PagoVista vista;
    private final ClienteRESTTicketPremium clienteRest;

    public PagoControlador(PagoVista vista, ClienteRESTTicketPremium clienteRest) {
        this.vista = vista;
        this.clienteRest = clienteRest;
    }

    public void cargarMonedas() {
        llamar(vista, clienteRest::listarMonedas, vista::mostrarMonedas);
    }

    /** comprador: cédula del cliente al que vende el administrador, o vacío; moneda: para ver el total, o null. */
    public void cotizar(String forma, int cuotas, String comprador, String moneda) {
        llamar(vista, () -> clienteRest.cotizarCompra(forma, "CREDITO".equals(forma) ? cuotas : null, comprador,
                moneda), vista::mostrarCotizacion);
    }

    public void comprar(String forma, int cuotas, Map<String, AsistenteModelo> asistentes, String comprador) {
        llamar(vista, () -> clienteRest.comprar(forma, "CREDITO".equals(forma) ? cuotas : null, asistentes, comprador),
                this::abrir);
    }

    private void abrir(FacturaModelo factura) {
        if (factura.isPendiente() && factura.getTokenQR() != null) {
            vista.abrirCobroQR(factura.getTokenQR());
        } else {
            vista.compraRealizada(factura);
        }
    }
}
