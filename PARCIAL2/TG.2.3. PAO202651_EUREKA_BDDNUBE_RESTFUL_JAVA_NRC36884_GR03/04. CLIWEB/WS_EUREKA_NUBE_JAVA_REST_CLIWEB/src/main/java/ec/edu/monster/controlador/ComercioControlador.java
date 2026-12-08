package ec.edu.monster.controlador;

import ec.edu.monster.modelo.CodigoQRModelo;
import ec.edu.monster.modelo.EstablecimientoModelo;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Administración de comercios y sus códigos QR (RF-13) e imagen del QR (RF-14), solo del cajero.
 * <ul>
 *   <li>GET /comercios: los comercios con sus QR; con ?qr=ID muestra además la imagen PNG que
 *       genera el servidor (ZXing, 300×300, base64) en un img.</li>
 *   <li>POST /comercios/generar: genera un QR nuevo para un comercio.</li>
 *   <li>POST /comercios/estado: activa o desactiva un QR.</li>
 * </ul>
 * Después de cada POST redirige a GET /comercios (Post/Redirect/Get): recargar no repite nada.
 */
@WebServlet(urlPatterns = {"/comercios", "/comercios/generar", "/comercios/estado"})
public class ComercioControlador extends ControladorBase {

    private static final String ACTIVO = "ACTIVO";
    private static final String INACTIVO = "INACTIVO";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        tomarAviso(req);
        try {
            List<EstablecimientoModelo> establecimientos = cliente(req).listarEstablecimientos();
            req.setAttribute("establecimientos", establecimientos);
            long idQr = numero(parametro(req, "qr"));
            if (idQr > 0) {
                CodigoQRModelo qr = buscarQR(establecimientos, idQr);
                req.setAttribute("qrElegido", qr);
                req.setAttribute("comercioElegido", qr == null ? null : buscarComercio(establecimientos, qr));
                req.setAttribute("imagenQR", cliente(req).obtenerImagenQR(idQr));
            }
        } catch (RuntimeException ex) {
            if (volverAlLoginSiCaduco(ex, req, resp)) {
                return;
            }
            mostrarMensaje(req, mensajeDe(ex), true);
        }
        mostrar("comercios", req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String ruta = req.getServletPath();
        try {
            if ("/comercios/generar".equals(ruta)) {
                long idEstablecimiento = positivo(parametro(req, "idEstablecimiento"), "El comercio");
                CodigoQRModelo qr = cliente(req).generarQR(idEstablecimiento);
                avisar(req, "Código QR generado. Ya se puede usar para cobrar.", false);
                redirigir("/comercios?qr=" + qr.getId(), req, resp);
                return;
            }
            if ("/comercios/estado".equals(ruta)) {
                long idQr = positivo(parametro(req, "idQr"), "El código QR");
                boolean activar = ACTIVO.equals(parametro(req, "estado"));
                CodigoQRModelo qr = cliente(req).cambiarEstadoQR(idQr, activar ? ACTIVO : INACTIVO);
                avisar(req, activar ? "Código QR activado." : "Código QR desactivado: ya no acepta pagos.", false);
                redirigir("/comercios?qr=" + qr.getId(), req, resp);
                return;
            }
        } catch (IllegalArgumentException ex) {
            avisar(req, ex.getMessage(), true);
        } catch (RuntimeException ex) {
            if (volverAlLoginSiCaduco(ex, req, resp)) {
                return;
            }
            avisar(req, mensajeDe(ex), true);
        }
        redirigir("/comercios", req, resp);
    }

    private static CodigoQRModelo buscarQR(List<EstablecimientoModelo> establecimientos, long idQr) {
        for (EstablecimientoModelo establecimiento : establecimientos) {
            for (CodigoQRModelo qr : establecimiento.getCodigos()) {
                if (qr.getId() == idQr) {
                    return qr;
                }
            }
        }
        return null;
    }

    private static EstablecimientoModelo buscarComercio(List<EstablecimientoModelo> establecimientos,
            CodigoQRModelo qr) {
        return establecimientos.stream().filter(e -> e.getId() == qr.getIdEstablecimiento()).findFirst().orElse(null);
    }

    private static long numero(String texto) {
        return texto.matches("\\d{1,18}") ? Long.parseLong(texto) : 0;
    }

    private static long positivo(String texto, String nombre) {
        long valor = numero(texto);
        if (valor <= 0) {
            throw new IllegalArgumentException(nombre + " no es válido. Vuelve a elegirlo de la lista.");
        }
        return valor;
    }
}
