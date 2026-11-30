package ec.edu.monster.controller;

import ec.edu.monster.model.CodigoQR;
import ec.edu.monster.service.PagoRechazadoException;
import ec.edu.monster.service.PagoService;
import ec.edu.monster.service.QRService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Confirmación del pago ({@code /pago/qr?token=...}). Valida el token (QR01-04, QR11) y muestra
 * el comercio, las cuentas propias activas y el importe. Dueña: Persona C.
 *
 * <p>Cada vez que se abre genera una clave de idempotencia nueva y la guarda en la sesión
 * asociada al token: si el formulario se envía dos veces, las dos llevan la misma clave y
 * PagoService cobra una sola vez (QR13).
 */
@WebServlet("/pago/qr")
public class PagoQRServlet extends ControladorBase {

    private static final String ATRIBUTO_CLAVES = "clavesPagoQR";

    private final QRService qrService = new QRService();
    private final PagoService pagoService = new PagoService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String token = req.getParameter("token");
        if (token == null || token.isBlank()) {
            avisar(req, "Escanea el código QR del comercio o escribe su token.", true);
            redirigir("/pago-qr", req, resp);
            return;
        }
        CodigoQR qr;
        try {
            qr = qrService.validarToken(token);
        } catch (PagoRechazadoException e) {
            avisar(req, e.getMessage(), true);
            redirigir("/pago-qr", req, resp);
            return;
        }
        String clave = UUID.randomUUID().toString();
        claves(req.getSession()).put(qr.getToken(), clave);

        req.setAttribute("qr", qr);
        req.setAttribute("cuentas", pagoService.listarCuentasParaPagar(usuario(req).getCodigoCliente()));
        req.setAttribute("claveIdempotencia", clave);
        mostrar("confirmar-pago", req, resp);
    }

    /** Clave de idempotencia que se entregó para ese token en esta sesión (o null). */
    static String claveEntregada(HttpSession sesion, String token) {
        return claves(sesion).get(token);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, String> claves(HttpSession sesion) {
        synchronized (sesion) {
            Object actual = sesion.getAttribute(ATRIBUTO_CLAVES);
            if (actual instanceof Map<?, ?> mapa) {
                return (Map<String, String>) mapa;
            }
            Map<String, String> nuevo = new ConcurrentHashMap<>();
            sesion.setAttribute(ATRIBUTO_CLAVES, nuevo);
            return nuevo;
        }
    }
}
