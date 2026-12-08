package ec.edu.monster.controlador;

import ec.edu.monster.modelo.CuentaModelo;
import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.modelo.TipoTransaccion;
import ec.edu.monster.modelo.TransaccionModelo;
import ec.edu.monster.servicio.CuentaRestService;
import ec.edu.monster.servicio.TransaccionRestService;
import ec.edu.monster.vista.TransaccionActivity;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Depósitos (RF-05) y retiros (RF-06), solo del cajero, y transferencias (RF-07), de los dos
 * roles: el cliente solo transfiere desde una de sus cuentas activas, que elige de una lista.
 * Valida los datos antes de enviarlos para orientar al usuario; el servidor vuelve a validar
 * todas las reglas de negocio.
 */
public class TransaccionControlador extends ControladorBase {

    private static final String ACTIVA = "ACTIVO";

    private final TransaccionActivity vista;
    private final TransaccionRestService servicio;
    private final CuentaRestService cuentas;
    private final SesionModelo sesion;

    public TransaccionControlador(TransaccionActivity vista, TransaccionRestService servicio,
            CuentaRestService cuentas, SesionModelo sesion) {
        this.vista = vista;
        this.servicio = servicio;
        this.cuentas = cuentas;
        this.sesion = sesion;
    }

    /** El depósito y el retiro son solo de ventanilla: el cliente solo transfiere. */
    public List<TipoTransaccion> tiposPermitidos() {
        return sesion.isCliente() ? Collections.singletonList(TipoTransaccion.TRANSFERENCIA)
                : Arrays.asList(TipoTransaccion.values());
    }

    /** El cliente elige la cuenta de origen entre sus cuentas activas. */
    public void cargarCuentasPropias() {
        if (!sesion.isCliente()) {
            return;
        }
        llamar(vista, () -> cuentasActivas(cuentas, sesion), vista::mostrarCuentasPropias);
    }

    /** Valida los datos escritos y, si son correctos, pide la confirmación antes de registrar nada. */
    public void preparar(TipoTransaccion tipo, String cuenta, String cuentaDestino, String textoImporte) {
        try {
            if (!tiposPermitidos().contains(tipo)) {
                throw new IllegalArgumentException("Tu tipo de usuario solo puede hacer transferencias.");
            }
            TransaccionModelo modelo = new TransaccionModelo(tipo, cuenta,
                    tipo == TipoTransaccion.TRANSFERENCIA ? cuentaDestino : null, Validacion.leerImporte(textoImporte));
            validar(modelo);
            vista.pedirConfirmacion(modelo);
        } catch (IllegalArgumentException ex) {
            vista.mostrarMensaje(ex.getMessage(), true);
        }
    }

    public void ejecutar(TransaccionModelo modelo) {
        try {
            validar(modelo);
        } catch (IllegalArgumentException ex) {
            vista.mostrarMensaje(ex.getMessage(), true);
            return;
        }
        String cuenta = modelo.getCuenta().trim();
        String token = sesion.getToken();
        llamar(vista, () -> {
            switch (modelo.getTipo()) {
                case DEPOSITO:
                    return servicio.depositar(token, cuenta, modelo.getImporte());
                case RETIRO:
                    return servicio.retirar(token, cuenta, modelo.getImporte());
                default:
                    return servicio.transferir(token, cuenta, modelo.getCuentaDestino().trim(), modelo.getImporte());
            }
        }, resultado -> vista.mostrarResultado(modelo, resultado));
    }

    /** Cuentas activas del cliente (se usa también en el pago con QR). */
    static List<CuentaModelo> cuentasActivas(CuentaRestService servicio, SesionModelo sesion) {
        List<CuentaModelo> activas = new ArrayList<>();
        for (CuentaModelo cuenta : servicio.listarMisCuentas(sesion.getToken()).getCuentas()) {
            if (ACTIVA.equals(cuenta.getEstado())) {
                activas.add(cuenta);
            }
        }
        return activas;
    }

    /** RN-01 y RN-04, con los mismos mensajes que la consola y el cliente web. */
    private static void validar(TransaccionModelo modelo) {
        if (modelo == null || modelo.getTipo() == null) {
            throw new IllegalArgumentException("Debe seleccionar el tipo de transacción.");
        }
        if (modelo.getTipo() == TipoTransaccion.TRANSFERENCIA) {
            String origen = Validacion.cuenta(modelo.getCuenta(), "La cuenta de origen");
            String destino = Validacion.cuenta(modelo.getCuentaDestino(), "La cuenta de destino");
            if (origen.equals(destino)) {
                throw new IllegalArgumentException("La cuenta de destino debe ser diferente de la cuenta de origen.");
            }
        } else {
            Validacion.cuenta(modelo.getCuenta(), "La cuenta");
        }
        Validacion.importe(modelo.getImporte());
    }
}
