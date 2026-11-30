package ec.edu.monster.controller;

import ec.edu.monster.config.JpaUtil;
import ec.edu.monster.model.Cuenta;
import ec.edu.monster.repository.CuentaRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Dashboard del cliente. Dueña: Persona A (lo completa con saldos y últimos movimientos).
 * En el esqueleto lista las cuentas del cliente y enlaza a todos los módulos.
 */
@WebServlet("/dashboard")
public class DashboardServlet extends ControladorBase {

    private final CuentaRepository cuentas = new CuentaRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String cliente = usuario(req).getCodigoCliente();
        List<Cuenta> lista = JpaUtil.consultar(em -> cuentas.listarPorCliente(em, cliente));
        req.setAttribute("cuentas", lista);
        mostrar("dashboard", req, resp);
    }
}
