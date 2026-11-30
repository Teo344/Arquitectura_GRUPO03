package ec.edu.monster.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Página del escáner ({@code /pago-qr}): lee el QR con la cámara (html5-qrcode, js/pago-qr.js)
 * o acepta el token escrito a mano, y abre {@code /pago/qr?token=...}. Dueña: Persona C.
 */
@WebServlet("/pago-qr")
public class MostrarPagoQRServlet extends ControladorBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        mostrar("pago-qr", req, resp);
    }
}
