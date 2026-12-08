package ec.edu.monster.controlador;

import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.ClienteWSEureka;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Coordina la vista de acceso y el servicio remoto de autenticación (RF-01). El login es uno
 * solo y recibe el tipo de usuario: CAJERO (ventanilla) o CLIENTE (banca en línea). Al cliente,
 * 5 intentos fallidos lo bloquean 5 minutos (AUTH-004, lo controla el servidor).
 */
@WebServlet(urlPatterns = {"", "/login"})
public class LoginControlador extends ControladorBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ClienteWSEureka clienteWs = cliente(req);
        if (clienteWs != null && clienteWs.getSesion() != null) {
            redirigir("/menu", req, resp);
            return;
        }
        tomarAviso(req);
        req.setAttribute("tipo", leerTipo(req.getParameter("tipo")));
        mostrar("login", req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String tipo = leerTipo(req.getParameter("tipo"));
        String usuario = parametro(req, "usuario");
        String clave = req.getParameter("clave");
        req.setAttribute("tipo", tipo);
        req.setAttribute("usuario", usuario);
        if (usuario.isEmpty() || clave == null || clave.isEmpty()) {
            mostrarMensaje(req, "Ingresa tu usuario y contraseña.", true);
            mostrar("login", req, resp);
            return;
        }

        try {
            // Los puertos SOAP se crean al primer intento: leer los WSDL también es una llamada de red
            ClienteWSEureka clienteWs = cliente(req);
            if (clienteWs == null) {
                clienteWs = new ClienteWSEureka();
                req.getSession().setAttribute(ATRIBUTO_CLIENTE, clienteWs);
            }
            clienteWs.iniciarSesion(tipo, usuario, clave, req.getRemoteAddr());
            // Nuevo identificador de sesión al autenticarse (fijación de sesión)
            req.changeSessionId();
            redirigir("/menu", req, resp);
        } catch (RuntimeException ex) {
            mostrarMensaje(req, mensajeDe(ex), true);
            mostrar("login", req, resp);
        }
    }

    /** CAJERO o CLIENTE; cualquier otro valor se toma como CAJERO. */
    private static String leerTipo(String texto) {
        return SesionModelo.CLIENTE.equalsIgnoreCase(texto == null ? "" : texto.trim())
                ? SesionModelo.CLIENTE : SesionModelo.CAJERO;
    }
}
