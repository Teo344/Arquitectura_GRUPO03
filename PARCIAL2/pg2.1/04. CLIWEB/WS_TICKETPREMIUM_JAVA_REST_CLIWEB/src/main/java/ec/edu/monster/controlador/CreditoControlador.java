package ec.edu.monster.controlador;

import ec.edu.monster.modelo.CreditoModelo;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Mis créditos directos con el banco: las cuotas pagadas, el saldo pendiente y la tabla de amortización
 * de cada uno. La siguiente cuota se paga desde una cuenta propia; el banco las cobra en orden y al
 * pagar la última el crédito queda CANCELADO.
 *
 * @author Antonio Revilla
 */
@WebServlet("/compras/creditos")
public class CreditoControlador extends ControladorBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        tomarAviso(req);
        Integer codigo = entero(req, "codigo");
        try {
            req.setAttribute("creditos", cliente(req).listarCreditos());
            if (codigo != null) {
                CreditoModelo credito = cliente(req).consultarCredito(codigo);
                req.setAttribute("credito", credito);
                if (credito.isActivo() && credito.getCedula().equals(sesionActiva(req).getCedula())) {
                    req.setAttribute("cuentas", cliente(req).listarCuentasBanco());
                }
            }
        } catch (RuntimeException ex) {
            if (volverAlLoginSiCaduco(ex, req, resp)) {
                return;
            }
            mostrarMensaje(req, mensajeDe(ex), true);
        }
        mostrar("creditos", req, resp);
    }

    /** Paga la siguiente cuota del crédito. */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Integer codigo = entero(req, "codigo");
        Integer numero = entero(req, "cuota");
        String cuenta = parametro(req, "cuenta");
        try {
            if (codigo == null || numero == null) {
                redirigir("/compras/creditos", req, resp);
                return;
            }
            if (cuenta.isEmpty()) {
                throw new IllegalArgumentException("Elige la cuenta desde la que pagas la cuota.");
            }
            CreditoModelo credito = cliente(req).pagarCuota(codigo, numero, cuenta);
            avisar(req, credito.isActivo() ? "Cuota " + numero + " pagada desde la cuenta " + cuenta + "."
                    : "Pagaste la última cuota: tu crédito quedó cancelado. ¡Gracias!", false);
        } catch (RuntimeException ex) {
            if (volverAlLoginSiCaduco(ex, req, resp)) {
                return;
            }
            avisar(req, mensajeDe(ex), true);
        }
        redirigir("/compras/creditos?codigo=" + codigo, req, resp);
    }
}
