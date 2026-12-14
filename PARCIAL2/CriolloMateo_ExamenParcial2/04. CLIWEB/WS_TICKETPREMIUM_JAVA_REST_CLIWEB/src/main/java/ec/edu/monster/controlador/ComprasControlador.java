package ec.edu.monster.controlador;

import ec.edu.monster.modelo.ErrorServicio;
import ec.edu.monster.modelo.Factura;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Mis compras (todas las facturas para un ADMIN), el detalle de una factura
 * con su tabla de amortización o su pago con QR, y la imagen del QR.
 *
 * @author Mateo Criollo
 */
@WebServlet({"/compras", "/factura", "/qr"})
public class ComprasControlador extends ControladorBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ClienteRESTTicketPremium rest = cliente(req);
        String numero = parametro(req, "numero");
        try {
            switch (req.getServletPath()) {
                case "/qr" -> {
                    byte[] png = rest.qr(numero);
                    resp.setContentType("image/png");
                    resp.getOutputStream().write(png);
                    return;
                }
                case "/factura" -> {
                    Factura factura = rest.factura(numero);
                    req.setAttribute("factura", factura);
                    if (factura.creditoCodigo() != null) {
                        req.setAttribute("credito", rest.amortizacion(numero));
                    }
                    if ("PENDIENTE".equals(factura.estado()) && !rest.getSesion().esAdmin()) {
                        req.setAttribute("cuentas", rest.cuentas());
                    }
                }
                default -> req.setAttribute("facturas", rest.facturas());
            }
        } catch (ErrorServicio ex) {
            if (req.getServletPath().equals("/qr")) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            if (manejar(ex, req, resp)) {
                return;
            }
        }
        mostrar(req.getServletPath().equals("/factura") ? "factura" : "compras", req, resp);
    }

    /** Pago con QR de una factura PENDIENTE desde una cuenta del cliente. */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String numero = parametro(req, "numero");
        try {
            cliente(req).pagarFacturaQr(numero, parametro(req, "cuenta"));
            avisar(req, "Pago con QR confirmado: la factura quedó EMITIDA.", false);
        } catch (ErrorServicio ex) {
            if (ex.requiereNuevoLogin()) {
                manejar(ex, req, resp);
                return;
            }
            avisar(req, ex.mensajeCompleto(), true);
        }
        redirigir("/factura?numero=" + numero, req, resp);
    }
}
