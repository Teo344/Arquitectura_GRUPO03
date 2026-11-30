package ec.edu.monster.controller;

import ec.edu.monster.model.Pago;
import ec.edu.monster.service.PagoRechazadoException;
import ec.edu.monster.service.PagoService;
import ec.edu.monster.service.QRService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Ejecuta el pago ({@code POST /pago/confirmar}, con csrf). Post/Redirect/Get: si sale bien
 * redirige al comprobante; si una regla no se cumple vuelve a {@code /pago/qr?token=...} con el
 * aviso. Dueña: Persona C.
 */
@WebServlet("/pago/confirmar")
public class ConfirmarPagoServlet extends ControladorBase {

    private static final Logger LOG = Logger.getLogger(ConfirmarPagoServlet.class.getName());

    private final PagoService pagoService = new PagoService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String token = req.getParameter("token");
        if (!QRService.esUuid(token)) {
            avisar(req, "El código QR no es válido.", true);
            redirigir("/pago-qr", req, resp);
            return;
        }
        token = token.trim().toLowerCase(Locale.ROOT);
        String volver = "/pago/qr?token=" + URLEncoder.encode(token, StandardCharsets.UTF_8);

        String clave = req.getParameter("claveIdempotencia");
        if (clave == null || !clave.equals(PagoQRServlet.claveEntregada(req.getSession(), token))) {
            avisar(req, "La página de pago caducó. Revisa los datos e intenta de nuevo.", true);
            redirigir(volver, req, resp);
            return;
        }
        try {
            Pago pago = pagoService.procesarPago(usuario(req).getCodigoCliente(), req.getParameter("cuenta"),
                    token, leerImporte(req.getParameter("importe")), clave);
            avisar(req, "Pago realizado. Comprobante " + pago.getReferencia() + ".", false);
            redirigir("/pagos/comprobante?ref=" + URLEncoder.encode(pago.getReferencia(), StandardCharsets.UTF_8),
                    req, resp);
        } catch (PagoRechazadoException e) {
            avisar(req, e.getMessage(), true);
            redirigir(volver, req, resp);
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Error al procesar un pago QR", e);
            avisar(req, "No se pudo completar el pago. Intenta de nuevo.", true);
            redirigir(volver, req, resp);
        }
    }

    /** Importe escrito por el cliente (acepta coma o punto decimal). */
    private static BigDecimal leerImporte(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new PagoRechazadoException("Escribe el importe solo con números, por ejemplo 45.50.");
        }
    }
}
