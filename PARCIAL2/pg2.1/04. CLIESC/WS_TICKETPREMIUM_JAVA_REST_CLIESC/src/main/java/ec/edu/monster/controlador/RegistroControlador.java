package ec.edu.monster.controlador;

import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.RegistroVista;
import java.util.Map;

/**
 * Registro de un cliente nuevo: valida lo escrito, crea la cuenta y deja la sesión iniciada.
 *
 * @author Antonio Revilla
 */
public class RegistroControlador extends ControladorBase {

    private static final int MINIMO_CLAVE = 6;

    private final RegistroVista vista;
    private ClienteRESTTicketPremium clienteRest;

    public RegistroControlador(RegistroVista vista) {
        this.vista = vista;
    }

    /** v: cedula, nombre, apellido, fechaNacimiento, genero, telefono, email, clave y clave2. */
    public void registrar(Map<String, String> v) {
        String falta = revisar(v);
        if (falta != null) {
            vista.mostrarMensaje(falta, true);
            return;
        }
        vista.setProcesando(true);
        vista.mostrarMensaje("Creando tu cuenta...", false);
        enSegundoPlano(() -> {
            try {
                if (clienteRest == null) {
                    clienteRest = new ClienteRESTTicketPremium();
                }
                SesionModelo sesion = clienteRest.registrarCliente(v.get("cedula"), v.get("nombre"), v.get("apellido"),
                        v.get("fechaNacimiento"), v.get("genero"), v.get("telefono"), v.get("email"), v.get("clave"));
                enPantalla(() -> {
                    vista.setProcesando(false);
                    vista.abrirMenu(clienteRest, sesion);
                });
            } catch (RuntimeException ex) {
                enPantalla(() -> {
                    vista.setProcesando(false);
                    vista.mostrarMensaje(mensajeDe(ex), true);
                });
            }
        });
    }

    private static String revisar(Map<String, String> v) {
        for (Map.Entry<String, String> campo : v.entrySet()) {
            if (campo.getValue().isBlank() && !"telefono".equals(campo.getKey())) {
                return "Completa todos los datos; solo el teléfono es opcional.";
            }
        }
        if (!v.get("cedula").matches("[0-9]{10}")) {
            return "La cédula debe tener 10 dígitos.";
        }
        if (!v.get("fechaNacimiento").matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
            return "Escribe la fecha de nacimiento como 1990-05-20.";
        }
        if (v.get("clave").length() < MINIMO_CLAVE) {
            return "La contraseña debe tener al menos " + MINIMO_CLAVE + " caracteres.";
        }
        return v.get("clave").equals(v.get("clave2")) ? null : "Las contraseñas no coinciden.";
    }
}
