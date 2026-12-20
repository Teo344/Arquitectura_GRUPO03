package ec.edu.monster.controlador;

import ec.edu.monster.servicio.AutenticacionRestService;
import ec.edu.monster.vista.LoginActivity;

/**
 * Inicio de sesión con cédula o correo; el rol de la sesión decide el menú.
 *
 * @author Antonio Revilla
 */
public class LoginControlador extends ControladorBase {

    private final LoginActivity vista;
    private final AutenticacionRestService autenticacion;

    public LoginControlador(LoginActivity vista, AutenticacionRestService autenticacion) {
        this.vista = vista;
        this.autenticacion = autenticacion;
    }

    public void iniciarSesion(String usuario, String clave) {
        String usuarioLimpio = usuario == null ? "" : usuario.trim();
        if (usuarioLimpio.isEmpty() || clave == null || clave.isEmpty()) {
            vista.mostrarMensaje("Ingresa tu cédula o correo y tu contraseña.", true);
            return;
        }
        llamar(vista, () -> autenticacion.iniciarSesion(usuarioLimpio, clave), vista::abrirMenu, error -> {
            vista.mostrarMensaje(mensajeDe(error), true);
            vista.limpiarClave();
        });
    }
}
