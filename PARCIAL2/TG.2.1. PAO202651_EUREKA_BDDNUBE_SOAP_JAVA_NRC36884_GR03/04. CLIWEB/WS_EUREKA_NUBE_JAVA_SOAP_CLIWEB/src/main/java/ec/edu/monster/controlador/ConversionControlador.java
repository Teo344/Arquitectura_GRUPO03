package ec.edu.monster.controlador;

import ec.edu.monster.modelo.SesionModelo;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

/**
 * Conversión de un importe entre monedas (RF-09, ambos roles) y equivalente de los saldos del
 * cliente en otra moneda (RF-10, solo cliente). La tasa la obtiene el servidor (Frankfurter, caché
 * de 30 minutos y tasa anterior con aviso si la API falla): el navegador nunca llama a la API.
 * Es una consulta, así que va por GET (/conversion?modo=importe&amp;importe=100&amp;origen=USD&amp;destino=PEN).
 */
@WebServlet("/conversion")
public class ConversionControlador extends ControladorBase {

    static final String MODO_IMPORTE = "importe";
    static final String MODO_SALDOS = "saldos";

    /** Sugerencias del campo de moneda: las de las cuentas de EurekaBank (USD, PEN) y el euro. */
    private static final List<String> MONEDAS_SUGERIDAS = List.of("USD", "PEN", "EUR");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        SesionModelo usuario = sesionActiva(req);
        String modo = MODO_SALDOS.equals(req.getParameter("modo")) && usuario.isCliente() ? MODO_SALDOS : MODO_IMPORTE;
        String importe = parametro(req, "importe");
        String origen = parametro(req, "origen");
        String destino = parametro(req, "destino");

        // Se consulta solo cuando llega el formulario (tiene la moneda de destino)
        if (req.getParameter("destino") != null) {
            try {
                if (MODO_IMPORTE.equals(modo)) {
                    BigDecimal valor = TransaccionControlador.leerImporte(importe);
                    if (valor.signum() < 0) {
                        throw new IllegalArgumentException("El importe no puede ser negativo.");
                    }
                    req.setAttribute("conversion", cliente(req).convertir(valor, moneda(origen), moneda(destino)));
                } else {
                    req.setAttribute("saldos", cliente(req).convertirSaldos(moneda(destino)));
                }
            } catch (IllegalArgumentException ex) {
                mostrarMensaje(req, ex.getMessage(), true);
            } catch (RuntimeException ex) {
                if (volverAlLoginSiCaduco(ex, req, resp)) {
                    return;
                }
                mostrarMensaje(req, mensajeDe(ex), true);
            }
        }

        req.setAttribute("modo", modo);
        req.setAttribute("importe", importe);
        req.setAttribute("origen", origen.toUpperCase(Locale.ROOT));
        req.setAttribute("destino", destino.toUpperCase(Locale.ROOT));
        req.setAttribute("monedas", MONEDAS_SUGERIDAS);
        mostrar("conversion", req, resp);
    }

    /** Código ISO de 3 letras en mayúsculas (USD, PEN, EUR...), el mismo formato que exige el servidor (CNV-001). */
    static String moneda(String texto) {
        String codigo = texto == null ? "" : texto.trim().toUpperCase(Locale.ROOT);
        if (!codigo.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("La moneda debe ser un código de 3 letras, por ejemplo USD, PEN o EUR.");
        }
        return codigo;
    }
}
