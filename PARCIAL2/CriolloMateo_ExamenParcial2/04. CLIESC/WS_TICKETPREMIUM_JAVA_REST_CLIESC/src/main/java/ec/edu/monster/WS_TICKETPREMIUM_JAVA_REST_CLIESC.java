package ec.edu.monster;

import ec.edu.monster.controlador.AppControlador;
import ec.edu.monster.vista.Tema;
import javax.swing.SwingUtilities;

/**
 * Cliente de escritorio (Swing) de TicketPremium: solo habla con la API REST
 * del servidor TicketPremium, nunca con la base de datos.
 *
 * @author Mateo Criollo
 */
public class WS_TICKETPREMIUM_JAVA_REST_CLIESC {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Tema.aplicar();
            new AppControlador().iniciar();
        });
    }
}
