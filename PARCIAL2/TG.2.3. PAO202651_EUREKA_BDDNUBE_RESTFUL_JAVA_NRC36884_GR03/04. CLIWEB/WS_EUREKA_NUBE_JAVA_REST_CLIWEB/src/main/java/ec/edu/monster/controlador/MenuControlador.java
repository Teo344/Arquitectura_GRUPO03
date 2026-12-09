package ec.edu.monster.controlador;

import ec.edu.monster.servicio.ClienteRESTEureka;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Controlador del menú principal: muestra las opciones según el rol de la sesión (la vista elige
 * el menú del cajero o el del cliente) y cierra la sesión (RF-02).
 */
@WebServlet(urlPatterns = {"/menu", "/salir"})
public class MenuControlador extends ControladorBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("/salir".equals(req.getServletPath())) {
            // Cerrar sesión cambia el estado: solo por POST
            redirigir("/menu", req, resp);
            return;
        }
        // Volver al menú cierra la pantalla anterior y olvida lo que mostraba
        HttpSession sesion = req.getSession();
        CuentaControlador.limpiar(sesion);
        TransaccionControlador.limpiar(sesion);
        PagoQRControlador.limpiar(sesion);
        tomarAviso(req);
        mostrar("menu", req, resp);
    }

    /**
     * Invalida el token en el servidor. Aunque el servidor no responda o el token ya haya
     * caducado, la sesión local termina y se vuelve al login.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        ClienteRESTEureka clienteWs = cliente(req);
        try {
            if (clienteWs != null) {
                clienteWs.cerrarSesion();
            }
        } catch (RuntimeException ignorada) {
            // La sesión local se descarta de todas formas (RF-02)
        }
        volverAlLogin("Sesión cerrada correctamente.", false, req, resp);
    }
}
