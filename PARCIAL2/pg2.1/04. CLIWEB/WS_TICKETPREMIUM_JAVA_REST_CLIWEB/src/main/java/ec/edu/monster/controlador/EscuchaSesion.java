package ec.edu.monster.controlador;

import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

/**
 * Cuando la sesión web termina (por inactividad o al invalidarla) también se
 * invalida el token en el servidor RESTful. Es el equivalente de
 * cerrar sesión en el escritorio al cerrar la ventana.
 *
 * @author Antonio Revilla
 */
@WebListener
public class EscuchaSesion implements HttpSessionListener {

    @Override
    public void sessionDestroyed(HttpSessionEvent evento) {
        if (evento.getSession().getAttribute(ControladorBase.ATRIBUTO_CLIENTE) instanceof ClienteRESTTicketPremium clienteRest) {
            try {
                clienteRest.cerrarSesion();
            } catch (RuntimeException ignorada) {
                // El token caduca solo en el servidor de todas formas
            }
        }
    }
}
