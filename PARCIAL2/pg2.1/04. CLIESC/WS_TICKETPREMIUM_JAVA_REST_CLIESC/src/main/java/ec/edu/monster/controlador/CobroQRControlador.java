package ec.edu.monster.controlador;

import ec.edu.monster.modelo.CobroQRModelo;
import ec.edu.monster.modelo.CuentaBancoModelo;
import ec.edu.monster.modelo.ErrorServicioModelo;
import ec.edu.monster.modelo.PagoQRModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.CobroQRVista;
import java.util.List;
import javax.swing.Timer;

/**
 * Cobro con QR: lee un código, muestra el cobro, lo paga desde una cuenta del banco o lo cancela.
 *
 * @author Antonio Revilla
 */
public class CobroQRControlador extends ControladorBase {

    private static final int CADA_MS = 5000;

    private final CobroQRVista vista;
    private final ClienteRESTTicketPremium clienteRest;
    private Timer vigia;
    private volatile boolean operando;

    public CobroQRControlador(CobroQRVista vista, ClienteRESTTicketPremium clienteRest) {
        this.vista = vista;
        this.clienteRest = clienteRest;
    }

    /**
     * Todo lo que se ve de un cobro: propia dice si la factura es de quien lo abre (o es el administrador), imagen y
     * cuentas solo llegan mientras está pendiente y comprobante cuando ya se pagó.
     */
    public record Cobro(CobroQRModelo cobro, boolean propia, byte[] imagen, List<CuentaBancoModelo> cuentas,
            PagoQRModelo comprobante) {
    }

    /** contenido: el texto del código QR (o solo su token). */
    public void leer(String contenido) {
        String token = ClienteRESTTicketPremium.tokenDeQR(contenido == null ? "" : contenido.trim());
        if (token == null) {
            vista.mostrarMensaje("Ese código no es un QR de pago de TicketPremium.", true);
            return;
        }
        cargar(token);
    }

    public void cargar(String token) {
        llamar(vista, () -> consultar(token), this::mostrar);
    }

    /** La clave de idempotencia evita un doble débito si se repite el mismo intento de pago. */
    public void pagar(String token, CuentaBancoModelo cuenta, String clave) {
        if (cuenta == null) {
            vista.mostrarMensaje("Elige la cuenta del banco que se debita.", true);
            return;
        }
        llamar(vista, () -> {
            operando = true;
            try {
                clienteRest.pagarQR(token, cuenta.getNumCuenta(), clave);
                return consultar(token);
            } finally {
                operando = false;
            }
        }, c -> {
            mostrar(c);
            vista.mostrarMensaje("¡Pago realizado! La factura " + c.cobro().getFactura() + " quedó pagada.", false);
        });
    }

    public void cancelar(String token) {
        llamar(vista, () -> {
            operando = true;
            try {
                clienteRest.cancelarQR(token);
                return consultar(token);
            } finally {
                operando = false;
            }
        }, c -> {
            mostrar(c);
            vista.mostrarMensaje("Cancelaste el pago: la factura quedó anulada y los asientos, libres.", false);
        });
    }

    public void verFactura(String numero) {
        llamar(vista, () -> clienteRest.consultarFactura(numero, null), vista::abrirFactura);
    }

    @Override
    public void detener() {
        super.detener();
        dejarDeVigilar();
    }

    private void mostrar(Cobro c) {
        vista.mostrarCobro(c);
        dejarDeVigilar();
        if (c.cobro().isPendiente()) {
            vigia = new Timer(CADA_MS, e -> revisar(c.cobro().getToken()));
            vigia.start();
        }
    }

    private void dejarDeVigilar() {
        if (vigia != null) {
            vigia.stop();
        }
    }

    /** Como el web: si el código pendiente se paga o se cancela desde otro equipo, la pantalla se actualiza sola. */
    private void revisar(String token) {
        if (operando) {
            return;
        }
        enSegundoPlano(() -> {
            try {
                if (!clienteRest.consultarCobroQR(token).isPendiente() && !operando) {
                    enPantalla(() -> {
                        if (vigia.isRunning()) {
                            dejarDeVigilar();
                            cargar(token);
                        }
                    });
                }
            } catch (RuntimeException ignorada) {
                // Sin conexión: se intenta de nuevo en el siguiente turno
            }
        });
    }

    private Cobro consultar(String token) {
        CobroQRModelo cobro = clienteRest.consultarCobroQR(token);
        return new Cobro(cobro, esPropia(cobro.getFactura()), cobro.isPendiente() ? clienteRest.imagenQR(token) : null,
                cobro.isPendiente() ? clienteRest.listarCuentasBanco() : List.of(),
                cobro.isPagado() ? clienteRest.consultarComprobanteQR(token) : null);
    }

    private boolean esPropia(String factura) {
        try {
            return clienteRest.consultarFactura(factura, null) != null;
        } catch (ErrorServicioModelo ex) {
            if (ex.requiereNuevoLogin()) {
                throw ex;
            }
            return false;
        }
    }
}
