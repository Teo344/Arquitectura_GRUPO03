package ec.edu.monster.controlador;

import ec.edu.monster.modelo.ErrorServicio;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Inicio de sesión con cédula o correo (POST /sesiones) y cierre (DELETE
 * /sesiones/actual).
 *
 * @author Mateo Criollo
 */
@WebServlet({"/login", "/salir"})
public class LoginControlador extends ControladorBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        mostrar("login", req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (req.getServletPath().equals("/salir")) {
            ClienteRESTTicketPremium cliente = cliente(req);
            if (cliente != null) {
                cliente.cerrarSesion();
            }
            req.getSession().invalidate();
            avisar(req, "Sesión cerrada.", false);
            redirigir("/login", req, resp);
            return;
        }
        String usuario = parametro(req, "usuario");
        String clave = req.getParameter("clave");
        if (usuario.isEmpty() || clave == null || clave.isEmpty()) {
            mensaje(req, "Ingrese su cédula o correo y su clave.", true);
            mostrar("login", req, resp);
            return;
        }
        ClienteRESTTicketPremium cliente = new ClienteRESTTicketPremium();
        try {
            cliente.iniciarSesion(usuario, clave);
        } catch (ErrorServicio ex) {
            req.setAttribute("usuario", usuario);
            mensaje(req, ex.mensajeCompleto(), true);
            mostrar("login", req, resp);
            return;
        }
        req.changeSessionId(); // evita la fijación de sesión
        req.getSession().setAttribute(ATRIBUTO_CLIENTE, cliente);
        req.getSession().setAttribute("usuarioSesion", cliente.getSesion());
        redirigir("/inicio", req, resp);
    }
}
