package ec.edu.monster.controlador;

import ec.edu.monster.modelo.PagoModelo;
import ec.edu.monster.modelo.PagoQRModelo;
import ec.edu.monster.modelo.QRValidadoModelo;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

/**
 * Pago con QR del cliente (RF-15, RF-16), comprobante (RF-17) e historial (RF-18).
 * <ol>
 *   <li>GET /pagos: leer el QR con la cámara o desde una imagen (html5-qrcode), o pegar su
 *       contenido o su token.</li>
 *   <li>POST /pagos/validar: el servidor valida el QR y devuelve el comercio.</li>
 *   <li>POST /pagos/preparar: valida la cuenta y el importe y pide la confirmación. Aquí se genera
 *       la clave de idempotencia, una sola vez: si el formulario llega dos veces con los mismos
 *       datos, se conserva la misma clave.</li>
 *   <li>POST /pagos/registrar: paga con el pago guardado en la sesión. Si la comunicación falla,
 *       el pago pendiente se conserva y el reintento envía la misma clave, así el servidor no
 *       cobra dos veces; si sale bien, redirige al comprobante (Post/Redirect/Get).</li>
 * </ol>
 */
@WebServlet(urlPatterns = {"/pagos", "/pagos/validar", "/pagos/preparar", "/pagos/registrar",
    "/pagos/comprobante", "/pagos/historial"})
public class PagoQRControlador extends ControladorBase {

    private static final String VALIDADO = "pago.validado";
    private static final String CUENTA = "pago.cuenta";
    private static final String IMPORTE = "pago.importe";
    private static final String PENDIENTE = "pago.pendiente";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/pagos/comprobante" -> comprobante(req, resp);
            case "/pagos/historial" -> historial(req, resp);
            default -> pantallaPago(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/pagos/validar" -> validar(req, resp);
            case "/pagos/preparar" -> preparar(req, resp);
            case "/pagos/registrar" -> registrar(req, resp);
            default -> redirigir("/pagos", req, resp);
        }
    }

    private void pantallaPago(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession sesion = req.getSession();
        if (req.getParameter("cancelar") != null) {
            // Cancelar en la confirmación vuelve al formulario; "Leer otro QR" empieza de nuevo
            sesion.removeAttribute(PENDIENTE);
            if ("todo".equals(req.getParameter("cancelar"))) {
                limpiar(sesion);
            }
            redirigir("/pagos", req, resp);
            return;
        }
        tomarAviso(req);
        mostrarFormulario(req, resp, (PagoQRModelo) sesion.getAttribute(PENDIENTE));
    }

    /** RF-15: el servidor valida el QR (formato, que exista, esté activo y no haya expirado). */
    private void validar(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession sesion = req.getSession();
        String contenido = parametro(req, "contenido");
        if (contenido.isEmpty()) {
            mostrarMensaje(req, "Pegue el contenido del QR (EUREKABANK|PAY|...) o su token.", true);
            req.setAttribute("contenido", contenido);
            mostrarFormulario(req, resp, null);
            return;
        }
        try {
            QRValidadoModelo validado = cliente(req).validarQR(contenido);
            limpiar(sesion);
            sesion.setAttribute(VALIDADO, validado);
            redirigir("/pagos", req, resp);
        } catch (RuntimeException ex) {
            if (volverAlLoginSiCaduco(ex, req, resp)) {
                return;
            }
            mostrarMensaje(req, mensajeDe(ex), true);
            req.setAttribute("contenido", contenido);
            mostrarFormulario(req, resp, null);
        }
    }

    private void preparar(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession sesion = req.getSession();
        QRValidadoModelo validado = (QRValidadoModelo) sesion.getAttribute(VALIDADO);
        if (validado == null) {
            redirigir("/pagos", req, resp);
            return;
        }
        String cuenta = parametro(req, "cuenta");
        String importeTexto = parametro(req, "importe");
        sesion.setAttribute(CUENTA, cuenta);
        sesion.setAttribute(IMPORTE, importeTexto);
        try {
            String origen = CuentaControlador.validarCuenta(cuenta, "La cuenta de origen");
            BigDecimal importe = TransaccionControlador.leerImporte(importeTexto);
            TransaccionControlador.validarImporte(importe);
            PagoQRModelo anterior = (PagoQRModelo) sesion.getAttribute(PENDIENTE);
            String clave = mismoPago(anterior, validado, origen, importe)
                    ? anterior.getClaveIdempotencia() : UUID.randomUUID().toString();
            PagoQRModelo pendiente = new PagoQRModelo(validado.getQr().getContenido(), validado.getEstablecimiento(),
                    origen, importe, clave);
            sesion.setAttribute(PENDIENTE, pendiente);
            mostrarFormulario(req, resp, pendiente);
        } catch (IllegalArgumentException ex) {
            sesion.removeAttribute(PENDIENTE);
            mostrarMensaje(req, ex.getMessage(), true);
            mostrarFormulario(req, resp, null);
        }
    }

    /** RF-16: paga con los datos confirmados (los de la sesión, no los que lleguen en el formulario). */
    private void registrar(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession sesion = req.getSession();
        PagoQRModelo pendiente = (PagoQRModelo) sesion.getAttribute(PENDIENTE);
        if (pendiente == null) {
            redirigir("/pagos", req, resp);
            return;
        }
        try {
            PagoModelo pago = cliente(req).pagarQR(pendiente.getContenidoQR(), pendiente.getCuentaOrigen(),
                    pendiente.getImporte(), pendiente.getClaveIdempotencia());
            limpiar(sesion);
            avisar(req, "Pago realizado correctamente.", false);
            redirigir("/pagos/comprobante?referencia=" + pago.getReferencia(), req, resp);
        } catch (RuntimeException ex) {
            if (volverAlLoginSiCaduco(ex, req, resp)) {
                return;
            }
            if (esErrorDelServidor(ex)) {
                // El servidor rechazó el pago (saldo, cuenta, QR...): no se cobró; se corrige y se confirma de nuevo
                sesion.removeAttribute(PENDIENTE);
                avisar(req, mensajeDe(ex), true);
            } else {
                // No se sabe si el pago llegó: se conserva la clave para reintentar sin cobrar dos veces
                avisar(req, mensajeDe(ex) + " Pulsa Pagar otra vez: si el pago ya se registró, no se cobrará "
                        + "de nuevo.", true);
            }
            redirigir("/pagos", req, resp);
        }
    }

    /** RF-17: comprobante de un pago del cliente por su referencia (PQR-AAAAMMDD-XXXXXX). */
    private void comprobante(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        tomarAviso(req);
        String referencia = parametro(req, "referencia").toUpperCase(Locale.ROOT);
        req.setAttribute("referencia", referencia);
        if (req.getParameter("referencia") != null) {
            if (referencia.isEmpty()) {
                mostrarMensaje(req, "Escriba la referencia del comprobante, por ejemplo PQR-20261130-ABC123.", true);
            } else {
                try {
                    req.setAttribute("pago", cliente(req).consultarComprobante(referencia));
                } catch (RuntimeException ex) {
                    if (volverAlLoginSiCaduco(ex, req, resp)) {
                        return;
                    }
                    mostrarMensaje(req, mensajeDe(ex), true);
                }
            }
        }
        mostrar("comprobante", req, resp);
    }

    /** RF-18: los pagos del cliente, el más reciente primero. */
    private void historial(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("pagos", cliente(req).historialPagos());
        } catch (RuntimeException ex) {
            if (volverAlLoginSiCaduco(ex, req, resp)) {
                return;
            }
            mostrarMensaje(req, mensajeDe(ex), true);
        }
        mostrar("historial", req, resp);
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse resp, PagoQRModelo pendiente)
            throws ServletException, IOException {
        HttpSession sesion = req.getSession();
        QRValidadoModelo validado = (QRValidadoModelo) sesion.getAttribute(VALIDADO);
        req.setAttribute("validado", validado);
        req.setAttribute("cuenta", sesion.getAttribute(CUENTA));
        req.setAttribute("importe", sesion.getAttribute(IMPORTE));
        req.setAttribute("pendiente", pendiente);
        if (validado != null) {
            try {
                req.setAttribute("cuentasPropias", CuentaControlador.cuentasActivas(cliente(req)));
            } catch (RuntimeException ex) {
                if (volverAlLoginSiCaduco(ex, req, resp)) {
                    return;
                }
                mostrarMensaje(req, mensajeDe(ex), true);
            }
        }
        mostrar("pagoqr", req, resp);
    }

    private static boolean mismoPago(PagoQRModelo anterior, QRValidadoModelo validado, String cuenta,
            BigDecimal importe) {
        return anterior != null
                && Objects.equals(anterior.getContenidoQR(), validado.getQr().getContenido())
                && anterior.getCuentaOrigen().equals(cuenta)
                && anterior.getImporte().compareTo(importe) == 0;
    }

    /** Al volver al menú o leer otro QR, se olvida el pago en curso. */
    static void limpiar(HttpSession sesion) {
        sesion.removeAttribute(VALIDADO);
        sesion.removeAttribute(CUENTA);
        sesion.removeAttribute(IMPORTE);
        sesion.removeAttribute(PENDIENTE);
    }
}
