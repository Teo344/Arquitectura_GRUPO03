package ec.edu.monster.controlador;

import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.PagoQRRestService;
import ec.edu.monster.vista.CobrosActivity;

/**
 * Cobros recibidos con QR (RF-19): el cajero ve los de todos los comercios; el cliente, solo los
 * de los comercios que cobran en sus cuentas (lo decide el servidor).
 */
public class CobrosControlador extends ControladorBase {

    private final CobrosActivity vista;
    private final PagoQRRestService servicio;
    private final SesionModelo sesion;

    public CobrosControlador(CobrosActivity vista, PagoQRRestService servicio, SesionModelo sesion) {
        this.vista = vista;
        this.servicio = servicio;
        this.sesion = sesion;
    }

    public void cargar() {
        llamar(vista, () -> servicio.cobrosRecibidos(sesion.getToken()), vista::mostrarCobros);
    }
}
