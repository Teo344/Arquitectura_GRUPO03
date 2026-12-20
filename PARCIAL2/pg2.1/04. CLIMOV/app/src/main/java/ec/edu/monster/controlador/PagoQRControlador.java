package ec.edu.monster.controlador;

import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.CompraRestService;
import ec.edu.monster.vista.PagosQRActivity;

/**
 * Mis pagos QR: historial de los pagos con QR del cliente (al abrir uno se ve su comprobante o se paga).
 *
 * @author Antonio Revilla
 */
public class PagoQRControlador extends ControladorBase {

    private final PagosQRActivity vista;
    private final CompraRestService compras;
    private final SesionModelo sesion;

    public PagoQRControlador(PagosQRActivity vista, CompraRestService compras, SesionModelo sesion) {
        this.vista = vista;
        this.compras = compras;
        this.sesion = sesion;
    }

    public void cargar() {
        llamar(vista, () -> compras.misPagosQR(sesion.getToken(), sesion.getCedula()), vista::mostrarPagos);
    }
}
