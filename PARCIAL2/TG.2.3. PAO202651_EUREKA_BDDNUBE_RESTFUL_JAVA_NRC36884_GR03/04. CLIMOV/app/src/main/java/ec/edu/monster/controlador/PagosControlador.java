package ec.edu.monster.controlador;

import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.PagoQRRestService;
import ec.edu.monster.vista.PagosActivity;
import java.util.Locale;

/** Historial de pagos con QR (RF-18) y comprobante por referencia (RF-17), solo del cliente. */
public class PagosControlador extends ControladorBase {

    private final PagosActivity vista;
    private final PagoQRRestService servicio;
    private final SesionModelo sesion;

    public PagosControlador(PagosActivity vista, PagoQRRestService servicio, SesionModelo sesion) {
        this.vista = vista;
        this.servicio = servicio;
        this.sesion = sesion;
    }

    public void cargarHistorial() {
        llamar(vista, () -> servicio.historialPagos(sesion.getToken()), vista::mostrarHistorial);
    }

    public void consultarComprobante(String referencia) {
        String codigo = referencia == null ? "" : referencia.trim().toUpperCase(Locale.ROOT);
        if (codigo.isEmpty()) {
            vista.mostrarMensaje("Escriba la referencia del comprobante, por ejemplo PQR-20261130-ABC123.", true);
            return;
        }
        llamar(vista, () -> servicio.consultarComprobante(sesion.getToken(), codigo), vista::mostrarComprobante);
    }
}
