package ec.edu.monster.controller;

import ec.edu.monster.config.Configuracion;
import ec.edu.monster.config.JpaUtil;
import ec.edu.monster.model.Cliente;
import ec.edu.monster.repository.ClienteRepository;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;

/**
 * SOLO PARA DESARROLLAR (app.modoDesarrollo=true en db.properties): entra sin clave como un
 * cliente existente, para que cada persona pruebe su módulo sin esperar el login real.
 *
 * <pre>
 *   /dev/login                          cliente 00005 (tiene cuenta en soles y en dólares)
 *   /dev/login?cliente=00001            otro cliente
 *   /dev/login?cliente=00005&amp;rol=ADMIN  con rol de administrador (pantallas /admin/*)
 *   /dev/login?cliente=00024&amp;ir=/comercio/cobros   entra y abre esa página (solo rutas locales)
 * </pre>
 * Con app.modoDesarrollo=false responde 404.
 */
@WebServlet("/dev/login")
public class DevLoginServlet extends ControladorBase {

    private final ClienteRepository clientes = new ClienteRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!Configuracion.modoDesarrollo()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String codigo = req.getParameter("cliente");
        if (codigo == null || !codigo.matches("\\d{5}")) {
            codigo = "00005";
        }
        String rol = SesionUsuario.ROL_ADMIN.equalsIgnoreCase(req.getParameter("rol"))
                ? SesionUsuario.ROL_ADMIN : SesionUsuario.ROL_CLIENTE;
        String buscado = codigo;
        Optional<Cliente> cliente = JpaUtil.consultar(em -> clientes.buscar(em, buscado));
        if (cliente.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "No existe el cliente " + codigo);
            return;
        }
        SesionUsuario.iniciar(req, new SesionUsuario(codigo, cliente.get().getNombreCompleto(), rol));
        PerfilSesion.completar(req, codigo);
        avisar(req, "Modo desarrollo: sesión iniciada como " + cliente.get().getNombreCompleto()
                + " (" + rol + ").", false);
        // ?ir=/ruta abre otra página de la aplicación (capturas de pantalla, pruebas). Solo rutas
        // locales: empieza con una sola "/" y sin "\\", para que no sirva de redirección abierta.
        String ir = req.getParameter("ir");
        boolean rutaLocal = ir != null && ir.matches("/[A-Za-z0-9/_?=&.-]*") && !ir.startsWith("//");
        redirigir(rutaLocal ? ir : "/dashboard", req, resp);
    }
}
