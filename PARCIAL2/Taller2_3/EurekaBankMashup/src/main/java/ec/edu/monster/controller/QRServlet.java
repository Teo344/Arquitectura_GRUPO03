package ec.edu.monster.controller;

import ec.edu.monster.service.QRService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;

/**
 * Imagen PNG de un código QR (ZXing, 300 x 300): {@code /qr/imagen?id=1}. Solo ADMIN (lo exige
 * FiltroSesion). Responde 404 si el QR no existe o está inactivo. Dueña: Persona C.
 */
@WebServlet("/qr/imagen")
public class QRServlet extends ControladorBase {

    private final QRService qrService = new QRService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = AdminQRServlet.leerId(req.getParameter("id"));
        Optional<byte[]> imagen = id == null ? Optional.empty() : qrService.imagen(id);
        if (imagen.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "El código QR no existe o está inactivo.");
            return;
        }
        resp.setContentType("image/png");
        resp.setHeader("Cache-Control", "no-store");
        resp.setContentLength(imagen.get().length);
        resp.getOutputStream().write(imagen.get());
    }
}
