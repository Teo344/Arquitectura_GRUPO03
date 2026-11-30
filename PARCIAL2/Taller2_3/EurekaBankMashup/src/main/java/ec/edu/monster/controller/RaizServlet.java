package ec.edu.monster.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** La raíz de la aplicación lleva al dashboard (o al login si no hay sesión). */
@WebServlet("")
public class RaizServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.sendRedirect(req.getContextPath() + (SesionUsuario.de(req) == null ? "/login" : "/dashboard"));
    }
}
