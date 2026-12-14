package ec.edu.monster.controlador;

import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.LoginVista;
import ec.edu.monster.vista.PrincipalVista;

/**
 * Navegación de la aplicación: login → ventana principal → (cerrar sesión o
 * token vencido) → login.
 *
 * @author Mateo Criollo
 */
public class AppControlador {

    private final ClienteRESTTicketPremium rest = new ClienteRESTTicketPremium();
    private PrincipalVista principal;

    public void iniciar() {
        Tarea.registrar(this);
        mostrarLogin(null);
    }

    public void mostrarLogin(String mensaje) {
        if (principal != null) {
            principal.dispose();
            principal = null;
        }
        new LoginVista(this, mensaje).setVisible(true);
    }

    /** Lo llama LoginVista con la sesión ya iniciada. */
    public void sesionIniciada() {
        principal = new PrincipalVista(this);
        principal.setVisible(true);
    }

    public void cerrarSesion() {
        Tarea.ejecutar(principal, () -> {
            rest.cerrarSesion();
            return null;
        }, r -> mostrarLogin("Sesión cerrada."));
    }

    public ClienteRESTTicketPremium rest() {
        return rest;
    }
}
