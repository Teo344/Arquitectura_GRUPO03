package ec.edu.monster.controlador;

import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.CuentaRestService;
import ec.edu.monster.vista.MisCuentasActivity;

/** Mis cuentas, saldos y total por moneda de las activas (RF-08), solo del cliente. */
public class MisCuentasControlador extends ControladorBase {

    private final MisCuentasActivity vista;
    private final CuentaRestService servicio;
    private final SesionModelo sesion;

    public MisCuentasControlador(MisCuentasActivity vista, CuentaRestService servicio, SesionModelo sesion) {
        this.vista = vista;
        this.servicio = servicio;
        this.sesion = sesion;
    }

    public void cargar() {
        llamar(vista, () -> servicio.listarMisCuentas(sesion.getToken()), vista::mostrarCuentas);
    }
}
