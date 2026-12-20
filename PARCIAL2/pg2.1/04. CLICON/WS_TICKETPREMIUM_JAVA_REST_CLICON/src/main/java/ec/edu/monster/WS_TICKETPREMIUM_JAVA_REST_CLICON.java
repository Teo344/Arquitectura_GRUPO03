package ec.edu.monster;

import ec.edu.monster.controlador.MenuControlador;
import ec.edu.monster.modelo.ErrorServicioModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.VistaConsola;

/** Punto de entrada del cliente de consola RESTful Java. Grupo 03. */
public final class WS_TICKETPREMIUM_JAVA_REST_CLICON {
    private WS_TICKETPREMIUM_JAVA_REST_CLICON() { }

    public static void main(String[] args) {
        VistaConsola vista = new VistaConsola();
        try {
            new MenuControlador(new ClienteRESTTicketPremium(), vista).iniciar();
        } catch (ErrorServicioModelo ex) {
            vista.error(ex);
        } catch (IllegalStateException ex) {
            vista.mensaje(ex.getMessage());
        }
    }
}
