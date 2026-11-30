package ec.edu.monster.controller;

import ec.edu.monster.model.Cuenta;
import ec.edu.monster.service.CuentaService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Mis cuentas (RF03, RF04). Dueña: Persona A. Lista las cuentas del cliente y la ficha de la
 * elegida con ?cuenta= (moneda, sucursal, fecha de creación, saldo, estado). Una cuenta ajena o
 * inexistente responde CTA-001.
 */
@WebServlet("/cuentas")
public class CuentasServlet extends ControladorNucleo {

    private final CuentaService servicio = new CuentaService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String cliente = usuario(req).getCodigoCliente();
        String elegida = req.getParameter("cuenta");
        try {
            List<Cuenta> cuentas = servicio.cuentasDelCliente(cliente);
            req.setAttribute("cuentas", cuentas);
            if (elegida == null && !cuentas.isEmpty()) {
                elegida = cuentas.get(0).getCodigo();
            }
            if (elegida != null) {
                req.setAttribute("cuenta", servicio.cuentaDelCliente(cliente, elegida));
            }
        } catch (RuntimeException e) {
            mostrarMensaje(req, mensajeDeError(e), true);
        }
        mostrar("cuentas", req, resp);
    }
}
