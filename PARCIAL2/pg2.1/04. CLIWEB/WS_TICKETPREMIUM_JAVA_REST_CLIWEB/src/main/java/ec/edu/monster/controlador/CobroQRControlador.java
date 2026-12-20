package ec.edu.monster.controlador;

import ec.edu.monster.modelo.CobroQRModelo;
import ec.edu.monster.modelo.ErrorServicioModelo;
import ec.edu.monster.modelo.PagoQRModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;

/**
 * Mashup de pagos con QR. El código de una factura lleva la dirección de esta página:
 * /PagoQR/{token} muestra el cobro (a quién, cuánto, hasta cuándo), su imagen y las cuentas de quien lo
 * abre para pagarlo. /PagoQR sin token es el lector: cámara, foto o contenido pegado.
 *
 * @author Antonio Revilla
 */
@WebServlet("/PagoQR/*")
public class CobroQRControlador extends ControladorBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] ruta = ruta(req);
        if (ruta.length == 0) {
            leer(req, resp);
        } else if (ruta.length == 2 && "imagen".equals(ruta[1])) {
            imagen(ruta[0], req, resp);
        } else if (ruta.length == 2 && "estado".equals(ruta[1])) {
            estado(ruta[0], req, resp);
        } else {
            cobro(ruta[0], req, resp);
        }
    }

    /** El lector: con el contenido de un código pasa al cobro de ese token. */
    private void leer(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        tomarAviso(req);
        String contenido = parametro(req, "contenido");
        if (!contenido.isEmpty()) {
            String token = ClienteRESTTicketPremium.tokenDeQR(contenido);
            if (token != null) {
                redirigir("/PagoQR/" + token, req, resp);
                return;
            }
            mostrarMensaje(req, "Ese código no es un QR de pago de TicketPremium.", true);
        }
        req.setAttribute("contenido", contenido);
        mostrar("cobroqr", req, resp);
    }

    private void cobro(String token, HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        tomarAviso(req);
        try {
            CobroQRModelo cobro = cliente(req).consultarCobroQR(token);
            req.setAttribute("cobro", cobro);
            req.setAttribute("propia", esPropia(req, cobro.getFactura()));
            if (cobro.isPendiente()) {
                req.setAttribute("cuentas", cliente(req).listarCuentasBanco());
                req.setAttribute("clave", UUID.randomUUID().toString());
            } else if (cobro.isPagado()) {
                req.setAttribute("comprobante", cliente(req).consultarComprobanteQR(token));
            }
        } catch (RuntimeException ex) {
            if (volverAlLoginSiCaduco(ex, req, resp)) {
                return;
            }
            mostrarMensaje(req, mensajeDe(ex), true);
        }
        mostrar("cobroqr", req, resp);
    }

    /** La factura es de quien abre el código (o es el administrador): puede verla y cancelarla. */
    private static boolean esPropia(HttpServletRequest req, String factura) {
        try {
            return cliente(req).consultarFactura(factura, null) != null;
        } catch (ErrorServicioModelo ex) {
            if (ex.requiereNuevoLogin()) {
                throw ex;
            }
            return false;
        }
    }

    /** PNG del código: el servidor exige la sesión, por eso el navegador lo pide aquí. */
    private void imagen(String token, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            byte[] png = cliente(req).imagenQR(token);
            resp.setContentType("image/png");
            resp.setContentLength(png.length);
            resp.getOutputStream().write(png);
        } catch (RuntimeException ex) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "La imagen del código no está disponible.");
        }
    }

    /** Estado del cobro en texto: la página lo consulta para enterarse si se pagó desde otro equipo. */
    private void estado(String token, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain;charset=UTF-8");
        try {
            resp.getWriter().write(cliente(req).consultarCobroQR(token).getEstado());
        } catch (RuntimeException ex) {
            resp.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        }
    }

    /** accion: pagar (con la cuenta elegida) o cancelar. */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String[] ruta = ruta(req);
        if (ruta.length == 0) {
            redirigir("/PagoQR", req, resp);
            return;
        }
        String token = ruta[0];
        try {
            if ("cancelar".equals(parametro(req, "accion"))) {
                cliente(req).cancelarQR(token);
                avisar(req, "Cancelaste el pago: la factura quedó anulada y los asientos, libres.", false);
            } else {
                String cuenta = parametro(req, "cuenta");
                if (cuenta.isEmpty()) {
                    throw new IllegalArgumentException("Elige la cuenta del banco que se debita.");
                }
                PagoQRModelo pago = cliente(req).pagarQR(token, cuenta, parametro(req, "clave"));
                avisar(req, "¡Pago realizado! La factura " + pago.getFactura() + " quedó pagada.", false);
            }
        } catch (RuntimeException ex) {
            if (volverAlLoginSiCaduco(ex, req, resp)) {
                return;
            }
            avisar(req, mensajeDe(ex), true);
        }
        redirigir("/PagoQR/" + token, req, resp);
    }

    /** Las partes de la dirección después de /PagoQR, solo con caracteres de un token. */
    private static String[] ruta(HttpServletRequest req) {
        String info = req.getPathInfo() == null ? "" : req.getPathInfo().replaceAll("^/+|/+$", "");
        return info.isEmpty() || !info.matches("[0-9A-Za-z_-]{1,64}(/[a-z]+)?") ? new String[0] : info.split("/");
    }
}
