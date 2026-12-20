package ec.edu.monster.controlador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Administración › Pagos QR: el dashboard de los cobros con QR (recibidos, pendientes y anulados). Un
 * cobro pendiente se puede cancelar: la factura se anula y sus asientos quedan libres.
 *
 * @author Antonio Revilla
 */
@WebServlet("/admin/qr")
public class AdminQRControlador extends ControladorBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        tomarAviso(req);
        try {
            req.setAttribute("cobros", cliente(req).cobrosQR());
        } catch (RuntimeException ex) {
            if (volverAlLoginSiCaduco(ex, req, resp)) {
                return;
            }
            mostrarMensaje(req, mensajeDe(ex), true);
        }
        mostrar("adminqr", req, resp);
    }

    /** Cancela el cobro pendiente con ese token. */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            cliente(req).cancelarQR(parametro(req, "token"));
            avisar(req, "Cobro cancelado: la factura quedó anulada y sus asientos, libres.", false);
        } catch (RuntimeException ex) {
            if (volverAlLoginSiCaduco(ex, req, resp)) {
                return;
            }
            avisar(req, mensajeDe(ex), true);
        }
        redirigir("/admin/qr", req, resp);
    }
}
