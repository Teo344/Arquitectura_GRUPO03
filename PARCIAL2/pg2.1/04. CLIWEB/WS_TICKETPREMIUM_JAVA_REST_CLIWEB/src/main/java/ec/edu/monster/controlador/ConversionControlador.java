package ec.edu.monster.controlador;

import ec.edu.monster.modelo.ConversionModelo;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Locale;

/**
 * Mashup de conversión de moneda: el precio de los boletos en la moneda del aficionado con la tasa de
 * la API Frankfurter (la consulta el servidor ). Desde Pago llega con el total.
 *
 * @author Antonio Revilla
 */
@WebServlet("/conversion")
public class ConversionControlador extends ControladorBase {

    private static final String ORIGEN_POR_DEFECTO = "USD";
    private static final String DESTINO_POR_DEFECTO = "MXN";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String importe = parametro(req, "importe").replace(",", "");
        String origen = moneda(parametro(req, "origen"), ORIGEN_POR_DEFECTO);
        String destino = moneda(parametro(req, "destino"), DESTINO_POR_DEFECTO);
        if ("1".equals(parametro(req, "invertir"))) {
            String temporal = origen;
            origen = destino;
            destino = temporal;
        }
        req.setAttribute("importe", importe.isEmpty() ? "100" : importe);
        req.setAttribute("origen", origen);
        req.setAttribute("destino", destino);
        try {
            req.setAttribute("monedas", cliente(req).listarMonedas());
            if (!importe.isEmpty()) {
                BigDecimal valor;
                try {
                    valor = new BigDecimal(importe);
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("Escribe el importe como número, por ejemplo 150.75.");
                }
                ConversionModelo conversion = cliente(req).convertirMoneda(valor, origen, destino);
                req.setAttribute("conversion", conversion);
            }
        } catch (IllegalArgumentException ex) {
            mostrarMensaje(req, ex.getMessage(), true);
        } catch (RuntimeException ex) {
            if (volverAlLoginSiCaduco(ex, req, resp)) {
                return;
            }
            mostrarMensaje(req, mensajeDe(ex), true);
        }
        mostrar("conversion", req, resp);
    }

    private static String moneda(String texto, String porDefecto) {
        String valor = texto.toUpperCase(Locale.ROOT);
        return valor.matches("[A-Z]{3}") ? valor : porDefecto;
    }
}
