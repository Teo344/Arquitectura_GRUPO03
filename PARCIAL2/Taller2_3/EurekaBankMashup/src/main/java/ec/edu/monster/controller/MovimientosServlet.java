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
 * Movimientos e historial (RF05, RF10). Dueña: Persona A. Antes de consultar verifica que la
 * cuenta (?cuenta=) sea del cliente de la sesión; si no, CTA-001.
 */
@WebServlet("/movimientos")
public class MovimientosServlet extends ControladorNucleo {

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
            req.setAttribute("cuentaElegida", elegida);
            if (elegida != null) {
                req.setAttribute("cuenta", servicio.cuentaDelCliente(cliente, elegida));
                req.setAttribute("movimientos", servicio.movimientos(cliente, elegida));
            }
        } catch (RuntimeException e) {
            mostrarMensaje(req, mensajeDeError(e), true);
        }
        mostrar("movimientos", req, resp);
    }
}
