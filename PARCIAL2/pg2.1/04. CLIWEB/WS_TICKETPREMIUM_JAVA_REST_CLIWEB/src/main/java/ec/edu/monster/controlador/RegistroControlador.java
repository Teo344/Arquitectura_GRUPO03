package ec.edu.monster.controlador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Crear cuenta: registra un cliente nuevo e inicia su sesión. El servidor valida los datos (cédula de 10
 * dígitos, mayoría de edad, correo que no se repita); si algo falla, el formulario vuelve con lo escrito.
 *
 * @author Antonio Revilla
 */
@WebServlet("/registro")
public class RegistroControlador extends ControladorBase {

    private static final String[] CAMPOS = {"cedula", "nombre", "apellido", "fechaNacimiento", "genero", "telefono",
        "email"};
    private static final int MINIMO_CLAVE = 6;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (sesionActiva(req) != null) {
            redirigir("/inicio", req, resp);
            return;
        }
        tomarAviso(req);
        mostrar("registro", req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        for (String campo : CAMPOS) {
            req.setAttribute(campo, parametro(req, campo));
        }
        String clave = req.getParameter("clave");
        try {
            validar(req, clave);
            clienteCreado(req).registrarCliente(parametro(req, "cedula"), parametro(req, "nombre"),
                    parametro(req, "apellido"), parametro(req, "fechaNacimiento"), parametro(req, "genero"),
                    parametro(req, "telefono"), parametro(req, "email"), clave);
            req.changeSessionId();
            avisar(req, "¡Tu cuenta está lista! Ya puedes comprar tus boletos.", false);
            redirigir(destino(req), req, resp);
        } catch (RuntimeException ex) {
            mostrarMensaje(req, mensajeDe(ex), true);
            mostrar("registro", req, resp);
        }
    }

    private static void validar(HttpServletRequest req, String clave) {
        for (String campo : CAMPOS) {
            if (parametro(req, campo).isEmpty() && !"telefono".equals(campo)) {
                throw new IllegalArgumentException("Completa todos los datos; solo el teléfono es opcional.");
            }
        }
        if (!parametro(req, "cedula").matches("[0-9]{10}")) {
            throw new IllegalArgumentException("La cédula debe tener 10 dígitos.");
        }
        if (clave == null || clave.length() < MINIMO_CLAVE) {
            throw new IllegalArgumentException("La contraseña debe tener al menos " + MINIMO_CLAVE + " caracteres.");
        }
        if (!clave.equals(req.getParameter("clave2"))) {
            throw new IllegalArgumentException("Las contraseñas no coinciden.");
        }
    }
}
