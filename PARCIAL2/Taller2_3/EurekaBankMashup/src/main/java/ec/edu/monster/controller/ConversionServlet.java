package ec.edu.monster.controller;

import ec.edu.monster.integration.MonedaNoAdmitidaException;
import ec.edu.monster.integration.ServicioExternoException;
import ec.edu.monster.model.ResultadoConversion;
import ec.edu.monster.service.ConversionService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Conversión de monedas (/conversion). Dueña: Persona B.
 *
 * <ul>
 *   <li>GET: formulario y "Mis saldos convertidos" (saldos de MySQL + tasa de Frankfurter).</li>
 *   <li>POST (con csrf): calcula y muestra el resultado en la misma vista. Aquí el forward
 *       está bien: la conversión es informativa y no cambia datos.</li>
 * </ul>
 */
@WebServlet("/conversion")
public class ConversionServlet extends ControladorBase {

    private static final Logger LOG = Logger.getLogger(ConversionServlet.class.getName());

    /** Sugerencias del campo de moneda (se puede escribir cualquier otro código ISO). */
    static final List<String> MONEDAS_SUGERIDAS = List.of(
            "PEN", "USD", "EUR", "GBP", "JPY", "CHF", "CAD", "MXN", "BRL", "CLP", "COP", "ARS", "CNY");

    private static final String ORIGEN_POR_DEFECTO = "USD";
    private static final String DESTINO_POR_DEFECTO = "EUR";
    private static final String IMPORTE_POR_DEFECTO = "100";

    private final ConversionService servicio = new ConversionService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        prepararFormulario(req, IMPORTE_POR_DEFECTO, ORIGEN_POR_DEFECTO, DESTINO_POR_DEFECTO);
        cargarSaldos(req, DESTINO_POR_DEFECTO);
        mostrar("conversion", req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String textoImporte = limpiar(req.getParameter("importe"));
        String origen = codigo(req.getParameter("origen"));
        String destino = codigo(req.getParameter("destino"));
        prepararFormulario(req, textoImporte, origen, destino);
        try {
            ResultadoConversion resultado = servicio.convertir(leerImporte(textoImporte), origen, destino);
            req.setAttribute("resultado", resultado);
        } catch (IllegalArgumentException | MonedaNoAdmitidaException | ServicioExternoException e) {
            mostrarMensaje(req, e.getMessage(), true);
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Error inesperado al convertir", e);
            mostrarMensaje(req, "No se pudo realizar la conversión.", true);
        }
        cargarSaldos(req, destino);
        mostrar("conversion", req, resp);
    }

    /** INT01–INT03: si falla la base o la moneda no sirve, la página igual se muestra. */
    private void cargarSaldos(HttpServletRequest req, String destino) {
        try {
            req.setAttribute("saldos", servicio.convertirSaldos(usuario(req).getCodigoCliente(), destino));
        } catch (IllegalArgumentException e) {
            // código de destino inválido: el error ya se muestra en el formulario
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "No se pudieron consultar los saldos del cliente", e);
            req.setAttribute("errorSaldos", "No fue posible consultar tus cuentas en este momento.");
        }
    }

    private static void prepararFormulario(HttpServletRequest req, String importe, String origen, String destino) {
        req.setAttribute("importe", importe);
        req.setAttribute("origen", origen);
        req.setAttribute("destino", destino);
        req.setAttribute("monedas", MONEDAS_SUGERIDAS);
    }

    /** Acepta "1500", "1500.50", "1,500.50" y "1500,50". */
    static BigDecimal leerImporte(String texto) {
        if (texto == null || texto.isEmpty()) {
            throw new IllegalArgumentException("Ingrese el importe a convertir.");
        }
        String normal = texto.replace(" ", "");
        normal = normal.contains(".") ? normal.replace(",", "") : normal.replace(',', '.');
        if (!normal.matches("\\d{1,13}(\\.\\d{1,6})?")) {
            throw new IllegalArgumentException("Ingrese un importe válido, por ejemplo 1500.50.");
        }
        return new BigDecimal(normal);
    }

    private static String codigo(String valor) {
        String limpio = limpiar(valor);
        return limpio == null ? "" : limpio.toUpperCase(Locale.ROOT);
    }

    private static String limpiar(String valor) {
        return valor == null ? null : valor.trim();
    }
}
