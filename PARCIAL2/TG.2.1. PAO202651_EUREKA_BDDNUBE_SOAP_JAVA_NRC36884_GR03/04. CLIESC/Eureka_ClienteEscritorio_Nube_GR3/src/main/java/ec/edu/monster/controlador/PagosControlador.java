package ec.edu.monster.controlador;

import ec.edu.monster.servicio.ClienteWSEureka;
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
    private final ClienteWSEureka clienteWs;

    public PagosControlador(PagosVista vista, ClienteWSEureka clienteWs) {
        this.vista = vista;
        this.clienteWs = clienteWs;
    }

    public void historial() {
        llamar(vista, () -> clienteWs.historialPagos(), vista::mostrarHistorial);
    }

    public void consultarComprobante(String referencia) {
        String texto = referencia == null ? "" : referencia.trim().toUpperCase(Locale.ROOT);
        if (!REFERENCIA.matcher(texto).matches()) {
            vista.mostrarMensaje("Escribe la referencia del comprobante, por ejemplo PQR-20261130-ABC123.", true);
            return;
        }
        llamar(vista, () -> clienteWs.consultarComprobante(texto), vista::mostrarComprobante);
    }

    public void cobrosRecibidos() {
        llamar(vista, () -> clienteWs.cobrosRecibidos(), vista::mostrarCobros);
    }
}
