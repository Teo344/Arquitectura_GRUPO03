package ec.edu.monster.controlador;

import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.LoginVista;

/**
 * Bienvenida: inicia sesión con la cédula o el correo y la contraseña. El servidor devuelve el rol (ADMIN o
 * CLIENTE) y el menú se arma con él.
 *
 * @author Antonio Revilla
 */
public class LoginControlador extends ControladorBase {

    private final LoginVista vista;
    private ClienteRESTTicketPremium clienteRest;

    public LoginControlador(LoginVista vista) {
        this.vista = vista;
    }

    public void iniciarSesion(String usuario, String clave) {
        String usuarioLimpio = usuario == null ? "" : usuario.trim();
        if (usuarioLimpio.isEmpty() || clave == null || clave.isEmpty()) {
            vista.mostrarMensaje("Ingresa tu cédula o correo y tu contraseña.", true);
            return;
        }
        vista.setProcesando(true);
        vista.mostrarMensaje("Conectando con el servidor...", false);
        enSegundoPlano(() -> {
            try {
                // El cliente REST se crea al primer intento: lee la dirección del servidor
                if (clienteRest == null) {
                    clienteRest = new ClienteRESTTicketPremium();
                }
                SesionModelo sesion = clienteRest.iniciarSesion(usuarioLimpio, clave);
                enPantalla(() -> {
                    vista.setProcesando(false);
                    vista.abrirMenu(clienteRest, sesion);
                });
            } catch (RuntimeException ex) {
                enPantalla(() -> {
                    vista.setProcesando(false);
                    vista.mostrarMensaje(mensajeDe(ex), true);
                    vista.limpiarClave();
                });
            }
        });
    }
}
