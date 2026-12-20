package ec.edu.monster.controlador;

import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Bienvenida: coordina la vista de acceso con el servicio de autenticación (cédula o correo y
 * contraseña).
 *
 * @author Antonio Revilla
 */
@WebServlet(urlPatterns = {"", "/login"})
public class LoginControlador extends ControladorBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ClienteRESTTicketPremium clienteRest = cliente(req);
        if (clienteRest != null && clienteRest.getSesion() != null) {
            redirigir("/inicio", req, resp);
            return;
        }
        tomarAviso(req);
        mostrar("login", req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String usuario = parametro(req, "usuario");
        String clave = req.getParameter("clave");
        req.setAttribute("usuario", usuario);
        if (usuario.isEmpty() || clave == null || clave.isEmpty()) {
            mostrarMensaje(req, "Ingresa tu cédula o correo y tu contraseña.", true);
            mostrar("login", req, resp);
            return;
        }
        try {
            clienteCreado(req).iniciarSesion(usuario, clave);
            // Nuevo identificador de sesión al autenticarse (fijación de sesión)
            req.changeSessionId();
            redirigir(destino(req), req, resp);
        } catch (RuntimeException ex) {
            mostrarMensaje(req, mensajeDe(ex), true);
            mostrar("login", req, resp);
        }
    }
}
