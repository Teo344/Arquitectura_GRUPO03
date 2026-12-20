package ec.edu.monster.servicio;

import ec.edu.monster.modelo.ErrorServicioModelo;
import ec.edu.monster.modelo.SesionModelo;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;

/**
 * Recurso /autenticacion: iniciar sesión, registrarse y cerrar sesión.
 *
 * @author Antonio Revilla
 */
public class AutenticacionRestService implements ContratoRest {

    private final ClienteRest cliente;

    public AutenticacionRestService() {
        this(new ClienteRest());
    }

    public AutenticacionRestService(ClienteRest cliente) {
        this.cliente = cliente;
    }

    /** usuario: cédula o correo. */
    public SesionModelo iniciarSesion(String usuario, String clave) {
        return leerSesion(cliente.solicitar("POST", "/autenticacion/login", null, ClienteRest.json("usuario", usuario, "clave", clave)));
    }

    /**
     * Crea una cuenta de cliente e inicia su sesión. fechaNacimiento: AAAA-MM-DD; genero: MASCULINO,
     * FEMENINO u OTRO.
     */
    public SesionModelo registrarCliente(String cedula, String nombre, String apellido, String fechaNacimiento,
            String genero, String telefono, String email, String clave) {
        return leerSesion(cliente.solicitar("POST", "/autenticacion/registro", null, ClienteRest.json("cedula", cedula, "nombre", nombre,
                "apellido", apellido, "fechaNacimiento", fechaNacimiento, "genero", genero,
                "telefono", ClienteRest.vacioANulo(telefono), "email", email, "clave", clave)));
    }

    private static SesionModelo leerSesion(Respuesta respuesta) {
        DatosSesion datos = ClienteRest.leer(respuesta, DatosSesion.class);
        if (datos.token == null || datos.token.trim().isEmpty()) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió el token de sesión.");
        }
        try {
            // El servidor envía la expiración en UTC
            return new SesionModelo(datos.token, LocalDateTime.parse(datos.expiraEn).toInstant(ZoneOffset.UTC),
                    datos.cedula, datos.nombre, datos.email, datos.rol);
        } catch (DateTimeParseException | NullPointerException ex) {
            throw new ErrorServicioModelo("El servidor devolvió una expiración de sesión inválida.", ex);
        }
    }

    /** Invalida el token en el servidor. */
    public void cerrarSesion(String token) {
        cliente.solicitar("POST", "/autenticacion/logout", token, null);
    }
}
