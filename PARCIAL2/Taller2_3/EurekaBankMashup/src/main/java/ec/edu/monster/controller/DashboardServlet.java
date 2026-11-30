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
 * Dashboard del cliente. Dueña: Persona A. Datos del cliente (RF02), cuentas con saldo y estado
 * (RF03, RF04), totales por moneda, últimos movimientos (RF10) y acceso a todos los módulos.
 */
@WebServlet("/dashboard")
public class DashboardServlet extends ControladorNucleo {

    private static final int ULTIMOS_MOVIMIENTOS = 5;

    private final CuentaService servicio = new CuentaService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String cliente = usuario(req).getCodigoCliente();
        try {
            List<Cuenta> cuentas = servicio.cuentasDelCliente(cliente);
            req.setAttribute("cliente", servicio.datosCliente(cliente));
            req.setAttribute("cuentas", cuentas);
            req.setAttribute("totales", CuentaService.totalesPorMoneda(cuentas));
            req.setAttribute("ultimos", servicio.ultimosMovimientos(cliente, ULTIMOS_MOVIMIENTOS));
        } catch (RuntimeException e) {
            mostrarMensaje(req, mensajeDeError(e), true);
        }
        mostrar("dashboard", req, resp);
    }
}
