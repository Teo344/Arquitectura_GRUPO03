package ec.edu.monster.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Página del localizador de agencias (/agencias). Dueña: Persona B.
 * Solo muestra la vista: las agencias llegan por /api/agencias y las rutas las calcula
 * js/mapa.js con OSRM, en el navegador.
 */
@WebServlet("/agencias")
public class AgenciasServlet extends ControladorBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        mostrar("agencias", req, resp);
    }
}
