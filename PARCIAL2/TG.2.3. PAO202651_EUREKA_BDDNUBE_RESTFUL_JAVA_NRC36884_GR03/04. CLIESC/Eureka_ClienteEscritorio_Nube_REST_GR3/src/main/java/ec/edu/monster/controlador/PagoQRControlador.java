package ec.edu.monster.controlador;

import ec.edu.monster.modelo.CuentaModelo;
import ec.edu.monster.modelo.QRValidadoModelo;
import ec.edu.monster.servicio.ClienteRESTEureka;
import ec.edu.monster.servicio.LectorQR;
import ec.edu.monster.vista.PagoQRVista;
import java.io.File;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Pago con QR del cliente: leer el QR (ZXing local o texto pegado), validarlo (RF-15), confirmar y pagar (RF-16).
 * <p>
 * La clave de idempotencia se genera una sola vez por pantalla de confirmación (al validar el QR) y se reutiliza si el
 * envío se reintenta (doble clic, error de red): el servidor devuelve el mismo comprobante y no cobra otra vez. Solo
 * se descarta cuando el pago se registró o se valida otro QR.
 */
public class PagoQRControlador extends ControladorBase {

    private final PagoQRVista vista;
    private final ClienteRESTEureka clienteRest;
    private String claveIdempotencia;

    public PagoQRControlador(PagoQRVista vista, ClienteRESTEureka clienteRest) {
        this.vista = vista;
        this.clienteRest = clienteRest;
    }

    /** Cuentas activas del cliente para elegir la de origen. */
    public void cargarCuentas() {
        llamar(vista, () -> clienteRest.listarMisCuentas(), mis -> vista.mostrarCuentas(mis.cuentas().stream()
                .filter(c -> "ACTIVO".equals(c.getEstado())).toList()));
    }

    /** Decodifica la imagen en la PC; el contenido leído se valida enseguida con el servidor. */
    public void leerImagen(File archivo) {
        String contenido;
        try {
            contenido = LectorQR.leer(archivo);
        } catch (IllegalArgumentException ex) {
            vista.mostrarMensaje(ex.getMessage(), true);
            return;
        }
        vista.mostrarContenidoLeido(contenido);
        validar(contenido);
    }

    public void validar(String contenido) {
        String texto = contenido == null ? "" : contenido.trim();
        if (texto.isEmpty()) {
            vista.mostrarMensaje("Elige la imagen del QR o pega su contenido (EUREKABANK|PAY|...) o su token.", true);
            return;
        }
        llamar(vista, () -> clienteRest.validarQR(texto), (QRValidadoModelo validado) -> {
            claveIdempotencia = UUID.randomUUID().toString();
            vista.mostrarComercio(validado);
        });
    }

    /** Valida los datos del pago y pide la confirmación antes de enviarlo. */
    public void preparar(QRValidadoModelo validado, CuentaModelo cuenta, String textoImporte) {
        BigDecimal[] importe = new BigDecimal[1];
        if (validar(vista, () -> {
            if (validado == null) {
                throw new IllegalArgumentException("Primero lee y valida el código QR del comercio.");
            }
            if (cuenta == null) {
                throw new IllegalArgumentException("Elige la cuenta desde la que vas a pagar.");
            }
            importe[0] = TransaccionControlador.leerImporte(textoImporte);
            TransaccionControlador.validarImporte(importe[0]);
        })) {
            vista.pedirConfirmacion(validado, cuenta, importe[0]);
        }
    }

    public void pagar(QRValidadoModelo validado, CuentaModelo cuenta, BigDecimal importe) {
        if (claveIdempotencia == null) {
            claveIdempotencia = UUID.randomUUID().toString();
        }
        String clave = claveIdempotencia;
        llamar(vista, () -> clienteRest.pagarQR(validado.qr().token(), cuenta.getCodigo(), importe, clave), pago -> {
            claveIdempotencia = null;
            vista.mostrarComprobante(pago);
        });
    }

    /**
     * La cuenta trae la descripción de su moneda (Dolares, Soles) y el comercio el código ISO (USD, PEN): sirve para
     * proponer una cuenta de la misma moneda. Si no coinciden, el servidor responde MOV-004.
     */
    public static boolean mismaMoneda(String descripcion, String iso) {
        if (descripcion == null || iso == null) {
            return false;
        }
        String d = descripcion.trim().toUpperCase(java.util.Locale.ROOT);
        return switch (iso) {
            case "USD" -> d.startsWith("DOLAR") || d.startsWith("DÓLAR") || d.equals("USD");
            case "PEN" -> d.startsWith("SOL") || d.equals("PEN");
            case "EUR" -> d.startsWith("EURO") || d.equals("EUR");
            default -> d.equals(iso);
        };
    }

    /** Solo para la prueba y el manual: la clave que se enviará en el próximo intento. */
    public String getClaveIdempotencia() {
        return claveIdempotencia;
    }
}
