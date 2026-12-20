package ec.edu.monster.controlador;

import ec.edu.monster.modelo.AsistenteModelo;
import ec.edu.monster.modelo.CotizacionModelo;
import ec.edu.monster.modelo.FacturaModelo;
import ec.edu.monster.modelo.ItemCarritoModelo;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pago (funcionalidad 3): forma de pago EFECTIVO (12 % de descuento), CREDITO directo (el banco evalúa
 * al cliente, da su monto máximo y la tabla de amortización de 3 a 18 cuotas) o QR. Los totales con IVA
 * los calcula el servidor, también en la moneda elegida. Al confirmar se registra la factura; con QR
 * queda pendiente y se pasa a su código (CobroQRControlador). El administrador puede vender a un cliente.
 *
 * @author Antonio Revilla
 */
@WebServlet("/pago")
public class PagoControlador extends ControladorBase {

    private static final String EFECTIVO = "EFECTIVO";
    private static final String CREDITO = "CREDITO";
    private static final String QR = "QR";
    private static final int CUOTAS_POR_DEFECTO = 6;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        tomarAviso(req);
        String forma = forma(req);
        Integer cuotas = entero(req, "cuotas");
        int numCuotas = cuotas == null || cuotas < 3 || cuotas > 18 ? CUOTAS_POR_DEFECTO : cuotas;
        String comprador = comprador(req);
        String moneda = moneda(req);
        req.setAttribute("forma", forma);
        req.setAttribute("cuotas", numCuotas);
        req.setAttribute("comprador", comprador);
        req.setAttribute("moneda", moneda);
        req.setAttribute("confirmar", "1".equals(parametro(req, "confirmar")));
        try {
            CotizacionModelo cotizacion = cliente(req).cotizarCompra(forma, CREDITO.equals(forma) ? numCuotas : null,
                    comprador, moneda);
            Map<String, AsistenteModelo> asistentes = CarritoControlador.asistentes(req.getSession());
            String falta = CarritoControlador.revisar(cotizacion.getItems(), asistentes);
            if (falta != null) {
                avisar(req, falta, true);
                redirigir("/carrito", req, resp);
                return;
            }
            req.setAttribute("cotizacion", cotizacion);
            req.setAttribute("asistentes", asistentes);
            cargarMonedas(req);
        } catch (RuntimeException ex) {
            if (volverAlLoginSiCaduco(ex, req, resp)) {
                return;
            }
            avisar(req, mensajeDe(ex), true);
            // Un cliente que no existe o una moneda sin tasa no sacan de la pantalla de pago
            redirigir(comprador.isEmpty() && moneda.isEmpty() ? "/carrito" : "/pago?forma=" + forma, req, resp);
            return;
        }
        mostrar("pago", req, resp);
    }

    private static String forma(HttpServletRequest req) {
        String forma = parametro(req, "forma");
        return CREDITO.equals(forma) || QR.equals(forma) ? forma : EFECTIVO;
    }

    /** Cédula del cliente al que vende el administrador; vacía: compra para sí. */
    private static String comprador(HttpServletRequest req) {
        return sesionActiva(req).isAdmin() ? parametro(req, "comprador") : "";
    }

    /** Registra la compra y muestra la factura o, con QR, el código para pagarla. */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String forma = forma(req);
        Integer cuotas = CREDITO.equals(forma) ? entero(req, "cuotas") : null;
        String comprador = comprador(req);
        try {
            // Solo los asientos que siguen en el carrito, con su asistente
            List<ItemCarritoModelo> items = cliente(req).verCarrito();
            Map<String, AsistenteModelo> escritos = CarritoControlador.asistentes(req.getSession());
            String falta = CarritoControlador.revisar(items, escritos);
            if (falta != null) {
                avisar(req, falta, true);
                redirigir("/carrito", req, resp);
                return;
            }
            Map<String, AsistenteModelo> asistentes = new LinkedHashMap<>();
            for (ItemCarritoModelo item : items) {
                asistentes.put(item.getAsiento().getCodigo(), escritos.get(item.getAsiento().getCodigo()));
            }
            FacturaModelo factura = cliente(req).comprar(forma, cuotas, asistentes, comprador);
            req.getSession().removeAttribute(CarritoControlador.ATRIBUTO_ASISTENTES);
            if (factura.isPendiente() && factura.getTokenQR() != null) {
                avisar(req, "Tus asientos están apartados. Paga el código para completar la compra.", false);
                redirigir("/PagoQR/" + factura.getTokenQR(), req, resp);
                return;
            }
            avisar(req, "¡Compra registrada! Factura N.º " + factura.getNumero() + ". Disfruta el partido.", false);
            redirigir("/compras/factura?numero=" + factura.getNumero(), req, resp);
        } catch (RuntimeException ex) {
            if (volverAlLoginSiCaduco(ex, req, resp)) {
                return;
            }
            avisar(req, mensajeDe(ex), true);
            redirigir("/pago?forma=" + forma + (cuotas == null ? "" : "&cuotas=" + cuotas)
                    + "&comprador=" + URLEncoder.encode(comprador, StandardCharsets.UTF_8), req, resp);
        }
    }
}
