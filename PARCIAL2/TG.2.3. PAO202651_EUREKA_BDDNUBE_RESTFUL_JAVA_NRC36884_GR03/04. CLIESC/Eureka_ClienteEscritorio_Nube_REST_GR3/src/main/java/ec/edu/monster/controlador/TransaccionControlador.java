package ec.edu.monster.controlador;

import ec.edu.monster.modelo.ResultadoTransaccionModelo;
import ec.edu.monster.modelo.TipoTransaccion;
import ec.edu.monster.modelo.TransaccionModelo;
import ec.edu.monster.servicio.ClienteRESTEureka;
import ec.edu.monster.vista.TransaccionVista;
import java.math.BigDecimal;

/**
 * Depósito (RF-05) y retiro (RF-06), solo de ventanilla, y transferencia (RF-07). El cliente transfiere solo desde
 * una cuenta propia: la elige de sus cuentas y el servidor lo vuelve a comprobar. Valida antes de enviar para orientar
 * al usuario; el servidor valida de nuevo todas las reglas.
 */
public class TransaccionControlador extends ControladorBase {

    // Mayor valor que admite DECIMAL(12,2) en el servidor
    private static final BigDecimal IMPORTE_MAXIMO = new BigDecimal("9999999999.99");

    private final TransaccionVista vista;
    private final ClienteRESTEureka clienteRest;

    public TransaccionControlador(TransaccionVista vista, ClienteRESTEureka clienteRest) {
        this.vista = vista;
        this.clienteRest = clienteRest;
    }

    /** Cliente: sus cuentas activas para elegir el origen de la transferencia (RF-08). */
    public void cargarCuentasPropias() {
        llamar(vista, () -> clienteRest.listarMisCuentas(), mis -> vista.mostrarCuentasPropias(mis.cuentas().stream()
                .filter(c -> "ACTIVO".equals(c.getEstado())).toList()));
    }

    /** Valida los datos y, si son correctos, pide la confirmación antes de registrar nada. */
    public void preparar(TipoTransaccion tipo, String cuenta, String cuentaDestino, String textoImporte) {
        try {
            TransaccionModelo modelo = new TransaccionModelo(tipo, cuenta,
                    tipo == TipoTransaccion.TRANSFERENCIA ? cuentaDestino : null, leerImporte(textoImporte));
            validar(modelo);
            vista.pedirConfirmacion(modelo);
        } catch (IllegalArgumentException ex) {
            vista.mostrarMensaje(ex.getMessage(), true);
        }
    }

    public void ejecutar(TransaccionModelo modelo) {
        if (!validar(vista, () -> validar(modelo))) {
            return;
        }
        String cuenta = modelo.getCuenta().trim();
        llamar(vista, () -> registrar(modelo, cuenta), (ResultadoTransaccionModelo resultado)
                -> vista.mostrarResultado(modelo, resultado));
    }

    private ResultadoTransaccionModelo registrar(TransaccionModelo modelo, String cuenta) {
        return switch (modelo.getTipo()) {
            case DEPOSITO -> clienteRest.depositar(cuenta, modelo.getImporte());
            case RETIRO -> clienteRest.retirar(cuenta, modelo.getImporte());
            case TRANSFERENCIA -> clienteRest.transferir(cuenta, modelo.getCuentaDestino().trim(), modelo.getImporte());
        };
    }

    private static void validar(TransaccionModelo modelo) {
        if (modelo == null || modelo.getTipo() == null) {
            throw new IllegalArgumentException("Debe seleccionar el tipo de transacción.");
        }
        if (modelo.getTipo() == TipoTransaccion.TRANSFERENCIA) {
            String origen = CuentaControlador.validarCuenta(modelo.getCuenta(), "La cuenta de origen");
            String destino = CuentaControlador.validarCuenta(modelo.getCuentaDestino(), "La cuenta de destino");
            if (origen.equals(destino)) {
                throw new IllegalArgumentException("La cuenta de destino debe ser diferente de la cuenta de origen.");
            }
        } else {
            CuentaControlador.validarCuenta(modelo.getCuenta(), "La cuenta");
        }
        validarImporte(modelo.getImporte());
    }

    /** Mayor que cero, máximo dos decimales y dentro de DECIMAL(12,2). También lo usan conversión y pago QR. */
    public static void validarImporte(BigDecimal importe) {
        if (importe == null || importe.signum() <= 0 || importe.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("El importe debe ser mayor que cero y tener como máximo dos decimales.");
        }
        if (importe.compareTo(IMPORTE_MAXIMO) > 0) {
            throw new IllegalArgumentException("El importe no puede superar 9999999999.99.");
        }
    }

    /** Acepta coma o punto decimal; el dinero se maneja siempre con BigDecimal. */
    public static BigDecimal leerImporte(String texto) {
        String valor = texto == null ? "" : texto.trim().replace(',', '.');
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("Ingresa el importe de la operación.");
        }
        try {
            return new BigDecimal(valor);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Ingresa un importe numérico válido, por ejemplo 150.50");
        }
    }
}
