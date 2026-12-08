package ec.edu.monster;

import ec.edu.monster.vista.Ventana;
import javax.swing.SwingUtilities;

/**
 * Cliente de escritorio Swing de EurekaBank v2 (SOAP Java con BDD en AWS RDS, Grupo 03). Solo consume el servidor
 * WS_EUREKA_NUBE_JAVA_SOAP: nunca se conecta a la base de datos. Misma identidad visual "Azul" y mismo MVC que el
 * escritorio de TG.1.1.
 */
public class Eureka_ClienteEscritorio_Nube_GR3 {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Ventana().abrirLogin(null, false));
    }
}
