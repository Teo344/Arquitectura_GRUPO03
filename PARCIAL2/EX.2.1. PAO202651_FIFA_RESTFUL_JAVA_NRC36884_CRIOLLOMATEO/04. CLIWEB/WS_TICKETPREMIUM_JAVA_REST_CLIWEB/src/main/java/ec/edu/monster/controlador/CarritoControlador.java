package ec.edu.monster.controlador;

import ec.edu.monster.modelo.Cotizacion;
import ec.edu.monster.modelo.ErrorServicio;
import ec.edu.monster.modelo.Factura;
import ec.edu.monster.modelo.ItemCompra;
import ec.edu.monster.modelo.Reserva;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Set;

/**
 * Carrito y pantalla de pago: ocupante por asiento, forma de pago (EFECTIVO
 * con 12 % de descuento, CREDITO con plazo de 3 a 18 meses, o QR), la
 * cotización con IVA, la evaluación del banco y la conversión del total a
 * otra moneda (mashup).
 *
 * @author Mateo Criollo
 */
@WebServlet("/carrito")
public class CarritoControlador extends ControladorBase {

    private static final Set<String> METODOS = Set.of("EFECTIVO", "CREDITO", "QR");
    private static final Set<String> MONEDAS = Set.of("MXN", "CAD", "EUR");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!cargarReservas(req, resp)) {
            return;
        }
        mostrar("carrito", req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ClienteRESTTicketPremium rest = cliente(req);
        String accion = parametro(req, "accion");
        try {
            if (accion.startsWith("liberar:")) {
                rest.liberar(accion.substring("liberar:".length()));
                avisar(req, "Asiento liberado.", false);
                redirigir("/carrito", req, resp);
                return;
            }
            String metodo = parametro(req, "metodoPago");
            if (!METODOS.contains(metodo)) {
                throw new ErrorServicio(null, "Elija una forma de pago.");
            }
            Integer plazo = "CREDITO".equals(metodo) ? Integer.valueOf(parametro(req, "plazoMeses")) : null;
            List<Reserva> reservas = rest.reservas();
            List<ItemCompra> items = reservas.stream()
                    .map(r -> new ItemCompra(r.asientoCodigo(), parametro(req, "ocupante_" + r.asientoCodigo())))
                    .toList();
            if ("pagar".equals(accion)) {
                Factura factura = rest.facturar(metodo, plazo, items);
                avisar(req, "QR".equals(metodo) ? "Factura creada: pague con el código QR antes de que venza."
                        : "Compra realizada. Factura " + factura.numero() + ".", false);
                redirigir("/factura?numero=" + factura.numero(), req, resp);
                return;
            }
            Cotizacion cotizacion = rest.cotizar(metodo, plazo, items);
            req.setAttribute("cotizacion", cotizacion);
            if ("CREDITO".equals(metodo)) {
                req.setAttribute("evaluacion", rest.evaluacionCredito());
            }
            String moneda = parametro(req, "moneda");
            if (MONEDAS.contains(moneda)) {
                req.setAttribute("conversion", rest.convertir(cotizacion.total(), moneda));
            }
        } catch (NumberFormatException ex) {
            mensaje(req, "Elija el plazo del crédito.", true);
        } catch (ErrorServicio ex) {
            if (manejar(ex, req, resp)) {
                return;
            }
        }
        if (cargarReservas(req, resp)) {
            mostrar("carrito", req, resp);
        }
    }

    private boolean cargarReservas(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            req.setAttribute("reservas", cliente(req).reservas());
            return true;
        } catch (ErrorServicio ex) {
            return !manejar(ex, req, resp);
        }
    }
}
