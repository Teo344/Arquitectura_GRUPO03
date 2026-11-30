package ec.edu.monster.controller;

import ec.edu.monster.service.PagoService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Pagos QR del cliente de la sesión, el más reciente primero ({@code /pagos/historial}, QR15). Dueña: Persona C. */
@WebServlet("/pagos/historial")
public class HistorialPagosServlet extends ControladorBase {

    private final PagoService pagoService = new PagoService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("pagos", pagoService.listarHistorial(usuario(req).getCodigoCliente()));
        mostrar("historial-pagos", req, resp);
    }
}
