package ec.edu.monster;

import ec.edu.monster.vista.Ventana;
import javax.swing.SwingUtilities;

/**
 * Cliente de escritorio Swing de TicketPremium FIFA 2026. Solo consume el servidor WS_TICKETPREMIUM_JAVA_REST: nunca
 * se conecta a la base de datos. Mismas pantallas, flujo y colores que el cliente web.
 *
 * @author Antonio Revilla
 */
public class WS_TICKETPREMIUM_JAVA_REST_CLIESC {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Ventana().abrirLogin(null, false));
    }
}
