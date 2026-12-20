package ec.edu.monster.controlador;

import ec.edu.monster.modelo.FacturaModelo;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Mis Compras: las facturas del cliente y el detalle de cada una (boletos, totales con IVA, el total en
 * otra moneda y, si fue a crédito, la tabla de amortización del banco). El administrador también abre
 * aquí cualquier factura.
 *
 * @author Antonio Revilla
 */
@WebServlet(urlPatterns = {"/compras", "/compras/factura"})
public class CompraControlador extends ControladorBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        tomarAviso(req);
        boolean detalle = "/compras/factura".equals(req.getServletPath());
        try {
            if (detalle) {
                String numero = parametro(req, "numero");
                if (numero.isEmpty()) {
                    redirigir("/compras", req, resp);
                    return;
                }
                String moneda = moneda(req);
                FacturaModelo factura = cliente(req).consultarFactura(numero, moneda);
                req.setAttribute("factura", factura);
                req.setAttribute("moneda", moneda);
                cargarMonedas(req);
                mostrar("factura", req, resp);
                return;
            }
            req.setAttribute("facturas", cliente(req).misCompras());
        } catch (RuntimeException ex) {
            if (volverAlLoginSiCaduco(ex, req, resp)) {
                return;
            }
            if (detalle) {
                avisar(req, mensajeDe(ex), true);
                redirigir("/compras", req, resp);
                return;
            }
            mostrarMensaje(req, mensajeDe(ex), true);
        }
        mostrar("compras", req, resp);
    }
}
