package ec.edu.monster.controlador;

import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.AdministracionRestService;
import ec.edu.monster.vista.AdminQRActivity;

/**
 * Administración de Pagos QR: dashboard de los cobros con código QR.
 *
 * @author Antonio Revilla
 */
public class AdminQRControlador extends ControladorBase {

    private final AdminQRActivity vista;
    private final AdministracionRestService administracion;
    private final SesionModelo sesion;

    public AdminQRControlador(AdminQRActivity vista, AdministracionRestService administracion, SesionModelo sesion) {
        this.vista = vista;
        this.administracion = administracion;
        this.sesion = sesion;
    }

    public void cargar() {
        llamar(vista, () -> administracion.cobrosQR(sesion.getToken()), vista::mostrarCobros);
    }
}
