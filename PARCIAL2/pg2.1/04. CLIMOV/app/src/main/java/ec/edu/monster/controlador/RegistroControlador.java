package ec.edu.monster.controlador;

import ec.edu.monster.servicio.AutenticacionRestService;
import ec.edu.monster.vista.RegistroActivity;
import java.util.Map;

/**
 * Registro de un cliente nuevo: valida lo escrito, crea la cuenta y deja la sesión iniciada.
 *
 * @author Antonio Revilla
 */
public class RegistroControlador extends ControladorBase {

    private static final int MINIMO_CLAVE = 6;
    private static final String[] OBLIGATORIOS = {"cedula", "nombre", "apellido", "fechaNacimiento", "genero", "email",
        "clave", "clave2"};

    private final RegistroActivity vista;
    private final AutenticacionRestService autenticacion;

    public RegistroControlador(RegistroActivity vista, AutenticacionRestService autenticacion) {
        this.vista = vista;
        this.autenticacion = autenticacion;
    }

    /** v: cedula, nombre, apellido, fechaNacimiento, genero, telefono, email, clave y clave2. */
    public void registrar(Map<String, String> v) {
        String falta = revisar(v);
        if (falta != null) {
            vista.mostrarMensaje(falta, true);
            return;
        }
        llamar(vista, () -> autenticacion.registrarCliente(valor(v, "cedula"), valor(v, "nombre"),
                valor(v, "apellido"), valor(v, "fechaNacimiento"), valor(v, "genero"), valor(v, "telefono"),
                valor(v, "email"), v.get("clave")), vista::abrirMenu);
    }

    private static String revisar(Map<String, String> v) {
        for (String campo : OBLIGATORIOS) {
            if (valor(v, campo).isEmpty()) {
                return "Completa todos los datos; solo el teléfono es opcional.";
            }
        }
        if (!valor(v, "cedula").matches("[0-9]{10}")) {
            return "La cédula debe tener 10 dígitos.";
        }
        if (!valor(v, "fechaNacimiento").matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
            return "Escribe la fecha de nacimiento como 1990-05-20.";
        }
        if (v.get("clave").length() < MINIMO_CLAVE) {
            return "La contraseña debe tener al menos " + MINIMO_CLAVE + " caracteres.";
        }
        return v.get("clave").equals(v.get("clave2")) ? null : "Las contraseñas no coinciden.";
    }

    private static String valor(Map<String, String> v, String campo) {
        String valor = v.get(campo);
        return valor == null ? "" : valor.trim();
    }
}
