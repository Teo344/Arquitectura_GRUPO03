package ec.edu.monster.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/** Cierra la sesión (POST con token CSRF, para que un enlace externo no pueda cerrarla). /logout es el nombre del taller. */
@WebServlet({"/salir", "/logout"})
public class SalirServlet extends ControladorBase {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession sesion = req.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
        avisar(req, "Sesión cerrada.", false);
        redirigir("/login", req, resp);
    }
}
