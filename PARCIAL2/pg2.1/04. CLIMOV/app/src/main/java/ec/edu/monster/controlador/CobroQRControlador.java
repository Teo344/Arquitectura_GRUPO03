package ec.edu.monster.controlador;

import android.os.Handler;
import android.os.Looper;
import ec.edu.monster.modelo.CobroQRModelo;
import ec.edu.monster.modelo.CuentaBancoModelo;
import ec.edu.monster.modelo.ErrorServicioModelo;
import ec.edu.monster.modelo.PagoQRModelo;
import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.CompraRestService;
import ec.edu.monster.vista.CobroQRActivity;
import java.util.ArrayList;
import java.util.List;

/**
 * Cobro con QR: lee un código, muestra el cobro, lo paga desde una cuenta del banco o lo cancela.
 *
 * @author Antonio Revilla
 */
public class CobroQRControlador extends ControladorBase {

    private static final int CADA_MS = 5000;

    private final CobroQRActivity vista;
    private final CompraRestService compras;
    private final SesionModelo sesion;
    private final Handler reloj = new Handler(Looper.getMainLooper());
    private volatile boolean operando;
    private String vigilado;

    public CobroQRControlador(CobroQRActivity vista, CompraRestService compras, SesionModelo sesion) {
        this.vista = vista;
        this.compras = compras;
        this.sesion = sesion;
    }

    /**
     * Todo lo que se ve de un cobro: propia dice si la factura es de quien lo abre (o es el administrador), imagen y
     * cuentas solo llegan mientras está pendiente y comprobante cuando ya se pagó.
     */
    public static class Cobro {

        public final CobroQRModelo cobro;
        public final boolean propia;
        public final byte[] imagen;
        public final List<CuentaBancoModelo> cuentas;
        public final PagoQRModelo comprobante;

        Cobro(CobroQRModelo cobro, boolean propia, byte[] imagen, List<CuentaBancoModelo> cuentas,
                PagoQRModelo comprobante) {
            this.cobro = cobro;
            this.propia = propia;
            this.imagen = imagen;
            this.cuentas = cuentas;
            this.comprobante = comprobante;
        }
    }

    /** contenido: el texto del código QR (o solo su token). */
    public void leer(String contenido) {
        String tokenQR = CompraRestService.tokenDeQR(contenido);
        if (tokenQR == null) {
            vista.mostrarMensaje("Ese código no es un QR de pago de TicketPremium.", true);
            return;
        }
        cargar(tokenQR);
    }

    public void cargar(String tokenQR) {
        llamar(vista, () -> consultar(tokenQR), this::mostrar);
    }

    /** La clave de idempotencia evita un doble débito si se repite el mismo intento de pago. */
    public void pagar(String tokenQR, CuentaBancoModelo cuenta, String clave) {
        if (cuenta == null) {
            vista.mostrarMensaje("Elige la cuenta del banco que se debita.", true);
            return;
        }
        llamar(vista, () -> {
            operando = true;
            try {
                compras.pagarQR(sesion.getToken(), tokenQR, cuenta.getNumCuenta(), clave);
                return consultar(tokenQR);
            } finally {
                operando = false;
            }
        }, c -> {
            mostrar(c);
            vista.mostrarMensaje("¡Pago realizado! La factura " + c.cobro.getFactura() + " quedó pagada.", false);
        });
    }

    public void cancelar(String tokenQR) {
        llamar(vista, () -> {
            operando = true;
            try {
                compras.cancelarQR(sesion.getToken(), tokenQR);
                return consultar(tokenQR);
            } finally {
                operando = false;
            }
        }, c -> {
            mostrar(c);
            vista.mostrarMensaje("Cancelaste el pago: la factura quedó anulada y los asientos, libres.", false);
        });
    }

    private void mostrar(Cobro c) {
        vista.mostrarCobro(c);
        vigilar(c);
    }

    /** Como el web: si el código pendiente se paga o se cancela desde otro equipo, la pantalla se actualiza sola. */
    public void vigilar(Cobro c) {
        dejarDeVigilar();
        if (c.cobro.isPendiente()) {
            vigilado = c.cobro.getToken();
            reloj.postDelayed(this::revisar, CADA_MS);
        }
    }

    public void dejarDeVigilar() {
        vigilado = null;
        reloj.removeCallbacksAndMessages(null);
    }

    private void revisar() {
        String tokenQR = vigilado;
        if (tokenQR == null) {
            return;
        }
        enSegundoPlano(() -> {
            boolean cambio = false;
            try {
                cambio = !operando && !compras.consultarCobroQR(sesion.getToken(), tokenQR).isPendiente() && !operando;
            } catch (RuntimeException ignorada) {
                // Sin conexión: se intenta de nuevo en el siguiente turno
            }
            boolean actualizar = cambio;
            enPantalla(() -> {
                if (!tokenQR.equals(vigilado)) {
                    return;
                }
                if (actualizar) {
                    dejarDeVigilar();
                    cargar(tokenQR);
                } else {
                    reloj.postDelayed(this::revisar, CADA_MS);
                }
            });
        });
    }

    @Override
    public void detener() {
        dejarDeVigilar();
        super.detener();
    }

    private Cobro consultar(String tokenQR) {
        String token = sesion.getToken();
        CobroQRModelo cobro = compras.consultarCobroQR(token, tokenQR);
        boolean pendiente = cobro.isPendiente();
        return new Cobro(cobro, esPropia(cobro.getFactura()), pendiente ? compras.imagenQR(token, tokenQR) : null,
                pendiente ? compras.listarCuentasBanco(token) : new ArrayList<>(),
                cobro.isPagado() ? compras.consultarComprobanteQR(token, tokenQR) : null);
    }

    private boolean esPropia(String factura) {
        try {
            return compras.consultarFactura(sesion.getToken(), factura, null) != null;
        } catch (ErrorServicioModelo ex) {
            if (ex.requiereNuevoLogin()) {
                throw ex;
            }
            return false;
        }
    }
}
