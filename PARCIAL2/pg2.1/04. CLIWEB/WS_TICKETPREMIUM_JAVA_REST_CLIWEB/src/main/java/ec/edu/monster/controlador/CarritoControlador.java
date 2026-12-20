package ec.edu.monster.controlador;

import ec.edu.monster.modelo.AsistenteModelo;
import ec.edu.monster.modelo.ItemCarritoModelo;
import ec.edu.monster.modelo.SesionModelo;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Carrito: los asientos reservados (de uno o varios partidos y localidades) con su precio. Aquí se
 * escribe quién se sentará en cada asiento (nombre y cédula) antes de pasar al pago; esos datos se
 * guardan en la sesión web hasta comprar.
 *
 * @author Antonio Revilla
 */
@WebServlet("/carrito")
public class CarritoControlador extends ControladorBase {

    /** Código del asiento → quién se sienta, para PagoControlador. */
    static final String ATRIBUTO_ASISTENTES = "asistentes";
    private static final int MAXIMO_NOMBRE = 100;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        tomarAviso(req);
        try {
            List<ItemCarritoModelo> items = cliente(req).verCarrito();
            Map<String, List<ItemCarritoModelo>> porPartido = new LinkedHashMap<>();
            BigDecimal subtotal = BigDecimal.ZERO;
            for (ItemCarritoModelo item : items) {
                porPartido.computeIfAbsent(item.getAsiento().getCodPartido(), p -> new ArrayList<>()).add(item);
                subtotal = subtotal.add(item.getPrecio() == null ? BigDecimal.ZERO : item.getPrecio());
            }
            req.setAttribute("items", items);
            req.setAttribute("porPartido", porPartido);
            req.setAttribute("subtotal", subtotal);
            req.setAttribute("venceEn", items.stream().map(ItemCarritoModelo::getVenceEn).filter(v -> v != null)
                    .min(String::compareTo).orElse(null));
            req.setAttribute("asistentes", sugeridos(items, asistentes(req.getSession()), sesionActiva(req)));
        } catch (RuntimeException ex) {
            if (volverAlLoginSiCaduco(ex, req, resp)) {
                return;
            }
            mostrarMensaje(req, mensajeDe(ex), true);
        }
        mostrar("carrito", req, resp);
    }

    /** accion: quitar (un asiento), vaciar o continuar (guarda los asistentes y pasa al pago). */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String accion = parametro(req, "accion");
            if ("quitar".equals(accion)) {
                cliente(req).liberarAsiento(parametro(req, "asiento"));
                avisar(req, "Asiento quitado del carrito.", false);
                redirigir("/carrito", req, resp);
                return;
            }
            if ("vaciar".equals(accion)) {
                cliente(req).vaciarCarrito();
                req.getSession().removeAttribute(ATRIBUTO_ASISTENTES);
                avisar(req, "Carrito vacío: los asientos quedaron libres.", false);
                redirigir("/carrito", req, resp);
                return;
            }
            List<ItemCarritoModelo> items = cliente(req).verCarrito();
            if (items.isEmpty()) {
                avisar(req, "Tu carrito está vacío: elige un partido y tus asientos.", true);
                redirigir("/partidos", req, resp);
                return;
            }
            String error = revisar(items, guardarEscritos(req, items));
            if (error != null) {
                avisar(req, error, true);
                redirigir("/carrito", req, resp);
                return;
            }
            redirigir("/pago", req, resp);
        } catch (RuntimeException ex) {
            if (volverAlLoginSiCaduco(ex, req, resp)) {
                return;
            }
            avisar(req, mensajeDe(ex), true);
            redirigir("/carrito", req, resp);
        }
    }

    /** Guarda en la sesión lo escrito (nombre_CODIGO y cedula_CODIGO) de los asientos del carrito. */
    private static Map<String, AsistenteModelo> guardarEscritos(HttpServletRequest req, List<ItemCarritoModelo> items) {
        Map<String, AsistenteModelo> asistentes = new LinkedHashMap<>();
        for (ItemCarritoModelo item : items) {
            String codigo = item.getAsiento().getCodigo();
            String nombre = parametro(req, "nombre_" + codigo);
            asistentes.put(codigo, new AsistenteModelo(
                    nombre.length() > MAXIMO_NOMBRE ? nombre.substring(0, MAXIMO_NOMBRE) : nombre,
                    parametro(req, "cedula_" + codigo)));
        }
        req.getSession().setAttribute(ATRIBUTO_ASISTENTES, asistentes);
        return asistentes;
    }

    /** Qué falta para continuar, o null: cada asiento con una persona distinta por partido. */
    static String revisar(List<ItemCarritoModelo> items, Map<String, AsistenteModelo> asistentes) {
        Set<String> presentes = new HashSet<>();
        for (ItemCarritoModelo item : items) {
            AsistenteModelo asistente = asistentes.get(item.getAsiento().getCodigo());
            String asiento = item.getAsiento().getEtiqueta() + " de " + item.getPartido();
            if (asistente == null || !asistente.isCompleto()) {
                return "Escribe el nombre y la cédula de quien se sentará en el asiento " + asiento + ".";
            }
            if (!asistente.isCedulaValida()) {
                return "La cédula de quien se sentará en el asiento " + asiento + " debe tener de 10 a 13 dígitos.";
            }
            if (!presentes.add(asistente.getCedula() + item.getFecha())) {
                return "La cédula " + asistente.getCedula() + " está en dos asientos de " + item.getPartido()
                        + ": cada asiento es para una persona distinta.";
            }
        }
        return null;
    }

    /** Lo ya escrito y, en el primer asiento libre de cada partido, quien compra. */
    private static Map<String, AsistenteModelo> sugeridos(List<ItemCarritoModelo> items,
            Map<String, AsistenteModelo> escritos, SesionModelo sesion) {
        Map<String, AsistenteModelo> sugeridos = new LinkedHashMap<>(escritos);
        Set<String> conComprador = new HashSet<>();
        for (ItemCarritoModelo item : items) {
            AsistenteModelo escrito = escritos.get(item.getAsiento().getCodigo());
            if (escrito != null && sesion.getCedula().equals(escrito.getCedula())) {
                conComprador.add(item.getFecha());
            }
        }
        for (ItemCarritoModelo item : items) {
            String codigo = item.getAsiento().getCodigo();
            if (!sugeridos.containsKey(codigo) && conComprador.add(item.getFecha())) {
                sugeridos.put(codigo, new AsistenteModelo(sesion.getNombre(), sesion.getCedula()));
            }
        }
        return sugeridos;
    }

    @SuppressWarnings("unchecked")
    static Map<String, AsistenteModelo> asistentes(HttpSession sesion) {
        Object valor = sesion.getAttribute(ATRIBUTO_ASISTENTES);
        return valor instanceof Map ? (Map<String, AsistenteModelo>) valor : new LinkedHashMap<>();
    }
}
