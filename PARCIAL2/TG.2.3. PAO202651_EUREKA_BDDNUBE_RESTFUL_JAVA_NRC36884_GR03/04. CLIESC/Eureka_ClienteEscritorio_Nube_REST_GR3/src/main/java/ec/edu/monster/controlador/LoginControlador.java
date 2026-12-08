package ec.edu.monster.controlador;

import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.modelo.TipoUsuario;
import ec.edu.monster.servicio.ClienteRESTEureka;
import ec.edu.monster.vista.LoginVista;

/**
 * Login único con tipo de usuario (RF-01): el cajero entra a la ventanilla y el cliente a la banca en línea. El
 * servidor devuelve el rol en la sesión y el menú se arma con él.
 */
public class LoginControlador extends ControladorBase {

    private final LoginVista vista;
    private ClienteRESTEureka clienteRest;

    public LoginControlador(LoginVista vista) {
        this.vista = vista;
    }

    public void iniciarSesion(TipoUsuario tipo, String usuario, String clave) {
        String usuarioLimpio = usuario == null ? "" : usuario.trim();
        if (tipo == null) {
            vista.mostrarMensaje("Elige si ingresas como cajero o como cliente.", true);
            return;
        }
        if (usuarioLimpio.isEmpty() || clave == null || clave.isEmpty()) {
            vista.mostrarMensaje("Ingresa tu usuario y contraseña.", true);
            return;
        }

        vista.setProcesando(true);
        vista.mostrarMensaje("Conectando con el servidor...", false);

        enSegundoPlano(() -> {
            try {
                // El cliente REST se crea al primer intento: lee servidor.properties y prepara el HttpClient
                if (clienteRest == null) {
                    clienteRest = new ClienteRESTEureka();
                }
                SesionModelo sesion = clienteRest.iniciarSesion(tipo.name(), usuarioLimpio, clave);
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
