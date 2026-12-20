package ec.edu.monster.controlador;

import ec.edu.monster.modelo.LocalidadModelo;
import ec.edu.monster.modelo.PlanoModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Selección de Asientos (funcionalidad 2): el plano del estadio con el estado de cada asiento y
 * las localidades con su precio oficial de la FIFA. Tocar un asiento libre lo agrega al carrito
 * (queda reservado 10 minutos); tocar uno propio lo quita.
 *
 * @author Antonio Revilla
 */
@WebServlet("/asientos")
public class AsientoControlador extends ControladorBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String partido = parametro(req, "partido");
        if (partido.isEmpty()) {
            redirigir("/partidos", req, resp);
            return;
        }
        tomarAviso(req);
        ClienteRESTTicketPremium clienteRest = cliente(req);
        try {
            PlanoModelo plano = clienteRest.consultarPlano(partido);
            // Precio y boletos que quedan según la FIFA, por código de localidad
            Map<String, LocalidadModelo> precios = new LinkedHashMap<>();
            for (LocalidadModelo localidad : clienteRest.listarLocalidades(partido)) {
                precios.put(localidad.getCodigoFifa(), localidad);
            }
            req.setAttribute("plano", plano);
            req.setAttribute("precios", precios);
        } catch (RuntimeException ex) {
            if (volverAlLoginSiCaduco(ex, req, resp)) {
                return;
            }
            avisar(req, mensajeDe(ex), true);
            redirigir("/partidos", req, resp);
            return;
        }
        mostrar("asientos", req, resp);
    }

    /** El botón del asiento envía reservar (agregar al carrito) o liberar (quitar), con su código. */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String partido = parametro(req, "partido");
        String sector = parametro(req, "sector");
        boolean liberar = !parametro(req, "liberar").isEmpty();
        String asiento = liberar ? parametro(req, "liberar") : parametro(req, "reservar");
        try {
            if (liberar) {
                cliente(req).liberarAsiento(asiento);
                avisar(req, "Quitaste el asiento " + etiqueta(asiento) + " del carrito.", false);
            } else {
                cliente(req).reservarAsiento(asiento);
                avisar(req, "Asiento " + etiqueta(asiento) + " agregado al carrito. Lo guardamos 10 minutos.", false);
            }
        } catch (RuntimeException ex) {
            if (volverAlLoginSiCaduco(ex, req, resp)) {
                return;
            }
            avisar(req, mensajeDe(ex), true);
        }
        redirigir("/asientos?partido=" + URLEncoder.encode(partido, StandardCharsets.UTF_8)
                + (sector.isEmpty() ? "" : "#" + sector), req, resp);
    }

    /** PAR-001-3-A01 → A01 */
    private static String etiqueta(String codigo) {
        int guion = codigo.lastIndexOf('-');
        return guion < 0 ? codigo : codigo.substring(guion + 1);
    }
}
