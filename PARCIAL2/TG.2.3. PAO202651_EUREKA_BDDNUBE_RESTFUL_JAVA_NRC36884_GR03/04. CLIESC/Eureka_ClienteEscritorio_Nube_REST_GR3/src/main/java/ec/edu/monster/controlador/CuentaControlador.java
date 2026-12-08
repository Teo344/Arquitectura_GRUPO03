package ec.edu.monster.controlador;

import ec.edu.monster.servicio.ClienteRESTEureka;
import ec.edu.monster.vista.CuentaVista;
import ec.edu.monster.vista.MisCuentasVista;
import java.util.regex.Pattern;

/**
 * Consulta de cuenta (RF-03), movimientos (RF-04) y mis cuentas con totales por moneda (RF-08). El cliente solo ve
 * sus cuentas: una ajena responde CTA-001, igual que una inexistente.
 */
public class CuentaControlador extends ControladorBase {

    private static final Pattern FORMATO_CUENTA = Pattern.compile("\\d{8}");

    private final ClienteRESTEureka clienteRest;

    public CuentaControlador(ClienteRESTEureka clienteRest) {
        this.clienteRest = clienteRest;
    }

    public void consultarCuenta(CuentaVista vista, String cuenta) {
        String[] codigo = new String[1];
        if (validar(vista, () -> codigo[0] = validarCuenta(cuenta, "La cuenta"))) {
            llamar(vista, () -> clienteRest.consultarCuenta(codigo[0]), vista::mostrarCuenta);
        }
    }

    public void consultarMovimientos(CuentaVista vista, String cuenta) {
        String[] codigo = new String[1];
        if (validar(vista, () -> codigo[0] = validarCuenta(cuenta, "La cuenta"))) {
            llamar(vista, () -> clienteRest.consultarMovimientos(codigo[0]),
                    movimientos -> vista.mostrarMovimientos(codigo[0], movimientos));
        }
    }

    public void listarMisCuentas(MisCuentasVista vista) {
        llamar(vista, () -> clienteRest.listarMisCuentas(), vista::mostrarCuentas);
    }

    public void consultarMovimientos(MisCuentasVista vista, String cuenta) {
        llamar(vista, () -> clienteRest.consultarMovimientos(cuenta), movimientos -> vista.mostrarMovimientos(cuenta,
                movimientos));
    }

    /** Mismo formato que exige el servidor (DATA-001): 8 dígitos. Devuelve el código sin espacios. */
    public static String validarCuenta(String cuenta, String nombre) {
        String codigo = cuenta == null ? "" : cuenta.trim();
        if (!FORMATO_CUENTA.matcher(codigo).matches()) {
            throw new IllegalArgumentException(nombre + " debe tener exactamente 8 dígitos (por ejemplo 00100001).");
        }
        return codigo;
    }
}
