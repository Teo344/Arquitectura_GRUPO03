package ec.edu.monster;

import ec.edu.monster.controlador.ControladorConsola;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.ConsolaVista;

/**
 * Cliente de consola de TicketPremium: solo habla con la API REST del
 * servidor TicketPremium, nunca con la base de datos.
 *
 * @author Mateo Criollo
 */
public class WS_TICKETPREMIUM_JAVA_REST_CLICON {

    public static void main(String[] args) {
        new ControladorConsola(new ConsolaVista(), new ClienteRESTTicketPremium()).iniciar();
    }
}
