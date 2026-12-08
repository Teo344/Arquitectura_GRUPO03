package ec.edu.monster.controlador;

import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.CuentaRestService;
import ec.edu.monster.vista.CuentaActivity;

/**
 * Consulta de cuenta (RF-03) y de movimientos (RF-04), para los dos roles: el cliente solo ve sus
 * cuentas (una ajena responde CTA-001).
 */
public class CuentaControlador extends ControladorBase {

    private final CuentaActivity vista;
    private final CuentaRestService servicio;
    private final SesionModelo sesion;

    public CuentaControlador(CuentaActivity vista, CuentaRestService servicio, SesionModelo sesion) {
        this.vista = vista;
        this.servicio = servicio;
        this.sesion = sesion;
    }

    public void consultarCuenta(String cuenta) {
        final String codigo;
        try {
            codigo = Validacion.cuenta(cuenta, "La cuenta");
        } catch (IllegalArgumentException ex) {
            vista.mostrarMensaje(ex.getMessage(), true);
            return;
        }
        llamar(vista, () -> servicio.consultarCuenta(sesion.getToken(), codigo), vista::mostrarCuenta);
    }

    public void consultarMovimientos(String cuenta) {
        final String codigo;
        try {
            codigo = Validacion.cuenta(cuenta, "La cuenta");
        } catch (IllegalArgumentException ex) {
            vista.mostrarMensaje(ex.getMessage(), true);
            return;
        }
        llamar(vista, () -> servicio.consultarMovimientos(sesion.getToken(), codigo),
                movimientos -> vista.mostrarMovimientos(codigo, movimientos));
    }
}
