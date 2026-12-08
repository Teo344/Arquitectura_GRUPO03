package ec.edu.monster.controlador;

import ec.edu.monster.servicio.ClienteRESTEureka;
import ec.edu.monster.vista.PagosVista;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Historial de pagos con QR (RF-18), comprobante de un pago (RF-17, solo el dueño del pago) y cobros recibidos por
 * los comercios (RF-19: el dueño ve los suyos y el cajero ve todos).
 */
public class PagosControlador extends ControladorBase {

    private static final Pattern REFERENCIA = Pattern.compile("[A-Z0-9-]{6,40}");

    private final PagosVista vista;
    private final ClienteRESTEureka clienteRest;

    public PagosControlador(PagosVista vista, ClienteRESTEureka clienteRest) {
        this.vista = vista;
        this.clienteRest = clienteRest;
    }

    public void historial() {
        llamar(vista, () -> clienteRest.historialPagos(), vista::mostrarHistorial);
    }

    public void consultarComprobante(String referencia) {
        String texto = referencia == null ? "" : referencia.trim().toUpperCase(Locale.ROOT);
        if (!REFERENCIA.matcher(texto).matches()) {
            vista.mostrarMensaje("Escribe la referencia del comprobante, por ejemplo PQR-20261130-ABC123.", true);
            return;
        }
        llamar(vista, () -> clienteRest.consultarComprobante(texto), vista::mostrarComprobante);
    }

    public void cobrosRecibidos() {
        llamar(vista, () -> clienteRest.cobrosRecibidos(), vista::mostrarCobros);
    }
}
