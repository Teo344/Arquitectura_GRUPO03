package ec.edu.monster.servicio;

import android.os.Build;
import ec.edu.monster.modelo.ErrorServicioModelo;
import ec.edu.monster.modelo.SesionModelo;
import com.google.gson.JsonObject;
import static ec.edu.monster.servicio.ClienteRest.*;

/** Acceso al servicio REST público de autenticación (AutenticacionWS): RF-01 y RF-02. */
public class AutenticacionRestService {


    private final ClienteRest cliente;

    public AutenticacionRestService() {
        this(new ClienteRest());
    }

    public AutenticacionRestService(ClienteRest cliente) {
        this.cliente = cliente;
    }

    /**
     * tipo: CAJERO o CLIENTE. equipo: nombre del dispositivo que el servidor guarda en
     * logsession.
     */
    public SesionModelo iniciarSesion(String tipo, String usuario, String clave) {
        JsonObject respuesta = cliente.solicitar("POST", "/autenticacion/login", null, json("tipo", tipo, "usuario", usuario, "clave", clave, "equipo", Build.MANUFACTURER + " " + Build.MODEL));

        String token = ClienteRest.texto(respuesta, "token");
        if (token == null || token.trim().isEmpty()) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió el token de sesión.");
        }
        return new SesionModelo(token, ClienteRest.texto(respuesta, "expiraEn"),
                ClienteRest.texto(respuesta, "codigoEmpleado"), ClienteRest.texto(respuesta, "nombreEmpleado"),
                ClienteRest.texto(respuesta, "codigoSucursal"), ClienteRest.texto(respuesta, "sucursal"),
                ClienteRest.texto(respuesta, "rol"), ClienteRest.texto(respuesta, "codigoCliente"));
    }

    /** Invalida el token en el servidor y registra la salida en logsession. */
    public void cerrarSesion(String token) {
        cliente.solicitar("POST", "/autenticacion/cerrar-sesion", token, null);
    }
}
