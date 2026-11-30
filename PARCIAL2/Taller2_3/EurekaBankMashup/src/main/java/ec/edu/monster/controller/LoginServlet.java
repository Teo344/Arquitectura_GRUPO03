package ec.edu.monster.controller;

import ec.edu.monster.config.Configuracion;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Login de clientes. Dueña: Persona A.
 *
 * <p>ESQUELETO: por ahora solo muestra la pantalla. La Persona A implementa el POST (usuario y
 * clave contra la tabla usuario_cliente con BCrypt) y, si es correcto, llama a
 * {@code SesionUsuario.iniciar(req, new SesionUsuario(codigoCliente, nombre, rol))} y redirige
 * a /dashboard. Mientras tanto se entra con /dev/login?cliente=00005.
 */
@WebServlet("/login")
public class LoginServlet extends ControladorBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (SesionUsuario.de(req) != null) {
            redirigir("/dashboard", req, resp);
            return;
        }
        req.setAttribute("modoDesarrollo", Configuracion.modoDesarrollo());
        mostrar("login", req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // TODO Persona A: validar usuario y clave (AutenticacionService) e iniciar la sesión.
        avisar(req, "El inicio de sesión todavía no está implementado.", true);
        redirigir("/login", req, resp);
    }
}
