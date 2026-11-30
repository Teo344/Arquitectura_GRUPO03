package ec.edu.monster.controller;

import ec.edu.monster.model.Pago;
import ec.edu.monster.service.PagoService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;

/**
 * Comprobante de un pago ({@code /pagos/comprobante?ref=PQR-...}). Solo lo ve el cliente que
 * pagó: para cualquier otro responde 404, sin revelar si la referencia existe (QR16).
 * Dueña: Persona C.
 */
@WebServlet("/pagos/comprobante")
public class ComprobanteServlet extends ControladorBase {

    private final PagoService pagoService = new PagoService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Optional<Pago> pago = pagoService.buscarComprobante(req.getParameter("ref"), usuario(req).getCodigoCliente());
        if (pago.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "No se encontró el comprobante.");
            return;
        }
        req.setAttribute("pago", pago.get());
        mostrar("comprobante", req, resp);
    }
}
