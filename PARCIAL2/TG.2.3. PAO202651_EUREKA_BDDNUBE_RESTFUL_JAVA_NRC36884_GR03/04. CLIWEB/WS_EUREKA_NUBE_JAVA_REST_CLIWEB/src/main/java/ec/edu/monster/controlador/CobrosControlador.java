package ec.edu.monster.controlador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Cobros recibidos con QR (RF-19): cantidad y total de los pagos completados, totales por
 * comercio y el detalle. El cajero ve los de todos los comercios; el cliente, solo los de los
 * comercios cuya cuenta receptora es suya (lo decide el servidor).
 */
@WebServlet("/cobros")
public class CobrosControlador extends ControladorBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("cobros", cliente(req).cobrosRecibidos());
        } catch (RuntimeException ex) {
            if (volverAlLoginSiCaduco(ex, req, resp)) {
                return;
            }
            mostrarMensaje(req, mensajeDe(ex), true);
        }
        mostrar("cobros", req, resp);
    }
}
