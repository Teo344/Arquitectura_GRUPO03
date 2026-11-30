package ec.edu.monster.controller;

import ec.edu.monster.model.CodigoQR;
import ec.edu.monster.service.PagoRechazadoException;
import ec.edu.monster.service.QRService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * Administración de códigos QR ({@code /admin/qr}, solo ADMIN por FiltroSesion). Dueña: Persona C.
 *
 * <ul>
 *   <li>GET: establecimientos con sus QR y la imagen de cada uno.</li>
 *   <li>POST accion=generar&amp;establecimiento=id: QR nuevo (solo comercios ACTIVOS).</li>
 *   <li>POST accion=estado&amp;qr=id: activa o desactiva el QR.</li>
 * </ul>
 */
@WebServlet("/admin/qr")
public class AdminQRServlet extends ControladorBase {

    private static final Logger LOG = Logger.getLogger(AdminQRServlet.class.getName());

    private final QRService qrService = new QRService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Map<Long, List<CodigoQR>> codigosPorEstablecimiento = qrService.listarCodigos().stream()
                .collect(Collectors.groupingBy(qr -> qr.getEstablecimiento().getId()));
        req.setAttribute("establecimientos", qrService.listarEstablecimientos());
        req.setAttribute("codigos", codigosPorEstablecimiento);
        mostrar("admin-qr", req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String accion = req.getParameter("accion");
        try {
            if ("generar".equals(accion)) {
                Long establecimiento = leerId(req.getParameter("establecimiento"));
                if (establecimiento == null) {
                    throw new PagoRechazadoException("Selecciona un establecimiento.");
                }
                CodigoQR qr = qrService.generarCodigo(establecimiento);
                avisar(req, "Código QR generado para " + qr.getEstablecimiento().getNombre() + ".", false);
            } else if ("estado".equals(accion)) {
                Long id = leerId(req.getParameter("qr"));
                if (id == null) {
                    throw new PagoRechazadoException("Selecciona un código QR.");
                }
                String estado = qrService.cambiarEstado(id);
                avisar(req, "El código QR " + id + " ahora está " + estado + ".", false);
            } else {
                avisar(req, "Acción no reconocida.", true);
            }
        } catch (PagoRechazadoException e) {
            avisar(req, e.getMessage(), true);
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Error en la administración de códigos QR", e);
            avisar(req, "No se pudo completar la operación.", true);
        }
        redirigir("/admin/qr", req, resp);
    }

    /** Id numérico positivo o null si el parámetro no es válido. */
    static Long leerId(String texto) {
        if (texto == null || !texto.matches("\\d{1,18}")) {
            return null;
        }
        long id = Long.parseLong(texto);
        return id > 0 ? id : null;
    }
}
