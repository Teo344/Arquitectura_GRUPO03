package ec.edu.monster.controller;

import ec.edu.monster.config.Configuracion;
import ec.edu.monster.service.AutenticacionService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Login de clientes (RF01). Dueña: Persona A. Usuario y clave contra usuario_cliente (BCrypt);
 * si son correctos, SesionUsuario.iniciar (nuevo id de sesión) y al dashboard. Si fallan,
 * vuelve al login con el mensaje y el usuario escrito (Post/Redirect/Get; la clave nunca se
 * devuelve a la página).
 */
@WebServlet("/login")
public class LoginServlet extends ControladorNucleo {

    private static final String ULTIMO_USUARIO = "loginUltimoUsuario";

    private final AutenticacionService autenticacion = new AutenticacionService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (SesionUsuario.de(req) != null) {
            redirigir("/dashboard", req, resp);
            return;
        }
        req.setAttribute("usuarioEscrito", tomarDeSesion(req, ULTIMO_USUARIO));
        req.setAttribute("modoDesarrollo", Configuracion.modoDesarrollo());
        mostrar("login", req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String usuario = req.getParameter("usuario");
        try {
            SesionUsuario sesion = autenticacion.autenticar(usuario, req.getParameter("clave"));
            SesionUsuario.iniciar(req, sesion);
            PerfilSesion.completar(req, sesion.getCodigoCliente());
            redirigir("/dashboard", req, resp);
        } catch (RuntimeException e) {
            avisar(req, mensajeDeError(e), true);
            if (usuario != null && usuario.length() <= 50) {
                req.getSession().setAttribute(ULTIMO_USUARIO, usuario.trim());
            }
            redirigir("/login", req, resp);
        }
    }
}
