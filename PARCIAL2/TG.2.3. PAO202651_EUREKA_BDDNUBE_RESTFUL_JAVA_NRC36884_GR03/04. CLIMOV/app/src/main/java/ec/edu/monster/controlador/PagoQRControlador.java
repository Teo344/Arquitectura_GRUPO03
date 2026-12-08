package ec.edu.monster.controlador;

import ec.edu.monster.modelo.PagoQRModelo;
import ec.edu.monster.modelo.QRValidadoModelo;
import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.CuentaRestService;
import ec.edu.monster.servicio.PagoQRRestService;
import ec.edu.monster.vista.PagoQRActivity;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Pago con QR del cliente (RF-15 y RF-16): validar el QR leído con la cámara o pegado, elegir la
 * cuenta y el importe, confirmar y pagar. La clave de idempotencia se genera una sola vez al pedir
 * la confirmación; si la comunicación falla, el reintento envía la misma clave y el servidor no
 * cobra dos veces. Si el servidor rechaza el pago (saldo, cuenta, QR...), no se cobró nada.
 */
public class PagoQRControlador extends ControladorBase {

    private final PagoQRActivity vista;
    private final PagoQRRestService servicio;
    private final CuentaRestService cuentas;
    private final SesionModelo sesion;
    private PagoQRModelo pendiente;

    public PagoQRControlador(PagoQRActivity vista, PagoQRRestService servicio, CuentaRestService cuentas,
            SesionModelo sesion) {
        this.vista = vista;
        this.servicio = servicio;
        this.cuentas = cuentas;
        this.sesion = sesion;
    }

    /** RF-15: el servidor valida el QR (formato, que exista, esté activo y no haya expirado). */
    public void validar(String contenido) {
        String texto = contenido == null ? "" : contenido.trim();
        if (texto.isEmpty()) {
            vista.mostrarMensaje("Pegue el contenido del QR (EUREKABANK|PAY|...) o su token.", true);
            return;
        }
        pendiente = null;
        llamar(vista, () -> servicio.validarQR(sesion.getToken(), texto), validado -> {
            vista.mostrarComercio(validado);
            cargarCuentas();
        });
    }

    private void cargarCuentas() {
        llamar(vista, () -> TransaccionControlador.cuentasActivas(cuentas, sesion), vista::mostrarCuentasPropias);
    }

    /** Valida la cuenta y el importe y pide la confirmación, con la clave de idempotencia del pago. */
    public void preparar(QRValidadoModelo validado, String cuenta, String textoImporte) {
        try {
            if (validado == null) {
                throw new IllegalArgumentException("Primero lee o pega el código QR del comercio.");
            }
            String origen = Validacion.cuenta(cuenta, "La cuenta de origen");
            BigDecimal importe = Validacion.leerImporte(textoImporte);
            Validacion.importe(importe);
            String contenido = validado.getQr().getContenido();
            String clave = mismoPago(contenido, origen, importe)
                    ? pendiente.getClaveIdempotencia() : UUID.randomUUID().toString();
            pendiente = new PagoQRModelo(contenido, validado.getEstablecimiento(), origen, importe, clave);
            vista.pedirConfirmacion(pendiente);
        } catch (IllegalArgumentException ex) {
            vista.mostrarMensaje(ex.getMessage(), true);
        }
    }

    /** RF-16: paga con los datos confirmados. */
    public void pagar(PagoQRModelo pago) {
        if (pago == null) {
            return;
        }
        llamar(vista, () -> servicio.pagarQR(sesion.getToken(), pago.getContenidoQR(), pago.getCuentaOrigen(),
                pago.getImporte(), pago.getClaveIdempotencia()), comprobante -> {
                    pendiente = null;
                    vista.mostrarComprobante(comprobante);
                }, error -> {
                    if (esErrorDelServidor(error)) {
                        pendiente = null;
                        vista.mostrarMensaje(mensajeDe(error), true);
                    } else {
                        // No se sabe si el pago llegó: se conserva la clave para reintentar sin cobrar dos veces
                        vista.permitirReintento(pago, mensajeDe(error)
                                + " Pulsa Reintentar pago: si ya se registró, no se cobrará de nuevo.");
                    }
                });
    }

    public void empezarDeNuevo() {
        pendiente = null;
    }

    private boolean mismoPago(String contenido, String cuenta, BigDecimal importe) {
        return pendiente != null && contenido != null && contenido.equals(pendiente.getContenidoQR())
                && cuenta.equals(pendiente.getCuentaOrigen()) && importe.compareTo(pendiente.getImporte()) == 0;
    }
}
