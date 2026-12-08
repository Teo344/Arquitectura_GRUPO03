package ec.edu.monster.controlador;

import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.AutenticacionSoapService;
import ec.edu.monster.vista.LoginActivity;

/**
 * Coordina la vista de acceso y el servicio remoto de autenticación (RF-01). El login es uno
 * solo y recibe el tipo de usuario: CAJERO (ventanilla) o CLIENTE (banca en línea). Al cliente,
 * 5 intentos fallidos lo bloquean 5 minutos (AUTH-004, lo controla el servidor).
 */
public class LoginControlador extends ControladorBase {

    private final LoginActivity vista;
    private final AutenticacionSoapService autenticacion;

    public LoginControlador(LoginActivity vista, AutenticacionSoapService autenticacion) {
        this.vista = vista;
        this.autenticacion = autenticacion;
    }

    public void iniciarSesion(String tipo, String usuario, String clave) {
        String usuarioLimpio = usuario == null ? "" : usuario.trim();
        if (usuarioLimpio.isEmpty() || clave == null || clave.isEmpty()) {
            vista.mostrarMensaje("Ingresa tu usuario y contraseña.", true);
            return;
        }
        String tipoValido = SesionModelo.CLIENTE.equals(tipo) ? SesionModelo.CLIENTE : SesionModelo.CAJERO;
        vista.mostrarMensaje("Conectando con el servidor...", false);
        llamar(vista, () -> autenticacion.iniciarSesion(tipoValido, usuarioLimpio, clave), vista::abrirMenu,
                error -> {
                    vista.mostrarMensaje(mensajeDe(error), true);
                    vista.limpiarClave();
                });
    }
}
