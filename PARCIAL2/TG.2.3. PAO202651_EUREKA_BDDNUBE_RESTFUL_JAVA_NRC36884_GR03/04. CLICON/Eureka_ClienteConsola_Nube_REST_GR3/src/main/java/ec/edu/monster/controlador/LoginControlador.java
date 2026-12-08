package ec.edu.monster.controlador;

import ec.edu.monster.modelo.LoginModelo;
import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.ClienteRESTEureka;

/** Coordina el inicio (con tipo de usuario) y cierre de sesión y comparte la capa de servicio con los demás controladores. */
public class LoginControlador {

    private final ClienteRESTEureka clienteWs;

    public LoginControlador() {
        this.clienteWs = new ClienteRESTEureka();
    }

    /** tipo: CAJERO o CLIENTE (el selector de la pantalla de login). */
    public SesionModelo autenticar(String tipo, LoginModelo modelo) {
        if (!"CAJERO".equals(tipo) && !"CLIENTE".equals(tipo)) {
            throw new IllegalArgumentException("Elija el tipo de usuario: cajero o cliente.");
        }
        if (modelo == null || modelo.getUsuario() == null || modelo.getUsuario().isBlank()
                || modelo.getContrasenia() == null || modelo.getContrasenia().isEmpty()) {
            throw new IllegalArgumentException("Usuario y contraseña son obligatorios.");
        }
        return clienteWs.iniciarSesion(tipo, modelo.getUsuario().trim(), modelo.getContrasenia());
    }

    public CuentaControlador crearControladorCuenta() {
        return new CuentaControlador(clienteWs);
    }

    public TransaccionControlador crearControladorTransaccion() {
        return new TransaccionControlador(clienteWs);
    }

    public ConversionControlador crearControladorConversion() {
        return new ConversionControlador(clienteWs);
    }

    public AgenciaControlador crearControladorAgencia() {
        return new AgenciaControlador(clienteWs);
    }

    public PagoQRControlador crearControladorPagoQR() {
        return new PagoQRControlador(clienteWs);
    }

    public SesionModelo getSesion() {
        return clienteWs.getSesion();
    }

    public String getEndpointActivo() {
        return clienteWs.getEndpointActivo();
    }

    public void cerrarSesion() {
        clienteWs.cerrarSesion();
    }
}
