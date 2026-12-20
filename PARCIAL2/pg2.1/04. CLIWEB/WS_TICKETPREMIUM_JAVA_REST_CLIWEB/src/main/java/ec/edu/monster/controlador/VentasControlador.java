package ec.edu.monster.controlador;

import ec.edu.monster.modelo.AsientoModelo;
import ec.edu.monster.modelo.PartidoModelo;
import ec.edu.monster.modelo.PlanoModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Ventas (solo ADMIN): el reporte Resumen de Ventas de un Partido (funcionalidad 4), todas las
 * facturas y la plantilla del estadio, que por cada asiento vendido muestra la factura, el
 * cliente y la persona que se sienta ahí.
 *
 * @author Antonio Revilla
 */
@WebServlet(urlPatterns = {"/admin/ventas", "/admin/plano"})
public class VentasControlador extends ControladorBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        tomarAviso(req);
        boolean esPlano = "/admin/plano".equals(req.getServletPath());
        String partido = parametro(req, "partido");
        req.setAttribute("partido", partido);
        ClienteRESTTicketPremium ws = cliente(req);
        try {
            List<PartidoModelo> partidos = ws.listarPartidosCatalogo();
            req.setAttribute("partidos", partidos);
            if (partido.isEmpty() && !partidos.isEmpty() && esPlano) {
                partido = partidos.get(0).getCodigo();
                req.setAttribute("partido", partido);
            }
            if (esPlano) {
                PlanoModelo plano = ws.consultarPlano(partido);
                req.setAttribute("plano", plano);
                String elegido = parametro(req, "asiento");
                for (AsientoModelo asiento : plano.getAsientos()) {
                    if (asiento.getCodigo().equals(elegido)) {
                        req.setAttribute("elegido", asiento);
                    }
                }
            } else {
                if (!partido.isEmpty()) {
                    req.setAttribute("reporte", ws.resumenVentas(partido));
                }
                req.setAttribute("facturas", ws.listarFacturas());
            }
        } catch (RuntimeException ex) {
            if (volverAlLoginSiCaduco(ex, req, resp)) {
                return;
            }
            mostrarMensaje(req, mensajeDe(ex), true);
        }
        mostrar(esPlano ? "plano" : "ventas", req, resp);
    }
}
