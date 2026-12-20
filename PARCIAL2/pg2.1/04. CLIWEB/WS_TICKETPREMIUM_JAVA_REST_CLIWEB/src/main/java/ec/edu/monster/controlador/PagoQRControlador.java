package ec.edu.monster.controlador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Mis pagos con QR y el comprobante electrónico del banco de cada uno.
 *
 * @author Antonio Revilla
 */
@WebServlet("/compras/pagosqr")
public class PagoQRControlador extends ControladorBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        tomarAviso(req);
        String referencia = parametro(req, "referencia");
        try {
            req.setAttribute("pagos", cliente(req).misPagosQR());
            if (!referencia.isEmpty()) {
                req.setAttribute("comprobante", cliente(req).consultarComprobanteQR(referencia));
            }
        } catch (RuntimeException ex) {
            if (volverAlLoginSiCaduco(ex, req, resp)) {
                return;
            }
            mostrarMensaje(req, mensajeDe(ex), true);
        }
        mostrar("pagosqr", req, resp);
    }
}
