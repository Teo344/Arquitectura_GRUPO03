package ec.edu.monster;

import ec.edu.monster.vista.Ventana;
import javax.swing.SwingUtilities;

/**
 * Cliente de escritorio Swing de EurekaBank v2 (RESTful Java con BDD en AWS RDS, Grupo 03). Solo consume el servidor
 * WS_EUREKA_NUBE_JAVA_REST: nunca se conecta a la base de datos. Misma identidad visual "Azul" y mismo MVC que el
 * escritorio SOAP de TG.2.1; solo cambia la capa servicio (ClienteRESTEureka).
 */
public class Eureka_ClienteEscritorio_Nube_REST_GR3 {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Ventana().abrirLogin(null, false));
    }
}
