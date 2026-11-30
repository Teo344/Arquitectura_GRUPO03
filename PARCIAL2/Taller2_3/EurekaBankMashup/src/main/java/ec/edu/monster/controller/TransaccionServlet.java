package ec.edu.monster.controller;

import ec.edu.monster.model.Cuenta;
import ec.edu.monster.service.CodigoError;
import ec.edu.monster.service.CuentaService;
import ec.edu.monster.service.OperacionRechazadaException;
import ec.edu.monster.service.ResultadoTransaccion;
import ec.edu.monster.service.SolicitudTransaccion;
import ec.edu.monster.service.TipoTransaccion;
import ec.edu.monster.service.TransaccionService;
import ec.edu.monster.service.Validacion;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Depósitos (RF06) y retiros (RF07). Dueña: Persona A. Flujo en tres pasos, todos con
 * Post/Redirect/Get:
 * <ol>
 *   <li>GET /deposito o /retiro: formulario (solo cuentas propias y activas).</li>
 *   <li>POST /transaccion/preparar: valida y deja la operación pendiente en la sesión; la vista
 *       abre el diálogo de confirmación.</li>
 *   <li>POST /transaccion/registrar: SACA la pendiente de la sesión y la ejecuta. Un segundo envío
 *       (F5, doble clic) ya no encuentra nada pendiente y no repite la operación.</li>
 * </ol>
 */
@WebServlet({"/deposito", "/retiro", "/transaccion/preparar", "/transaccion/registrar"})
public class TransaccionServlet extends ControladorNucleo {

    private static final String PENDIENTE = "transaccionPendiente";
    private static final String REGISTRADA = "transaccionRegistrada";
    private static final String FORMULARIO = "transaccionFormulario";

    private final CuentaService cuentas = new CuentaService();
    private final TransaccionService transacciones = new TransaccionService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        TipoTransaccion tipo = TipoTransaccion.desdeRuta(req.getServletPath());
        if (req.getParameter("cancelar") != null) {
            tomarDeSesion(req, PENDIENTE);
            redirigir(tipo.getRuta(), req, resp);
            return;
        }
        String cliente = usuario(req).getCodigoCliente();
        try {
            List<Cuenta> activas = cuentas.cuentasActivas(cliente);
            req.setAttribute("cuentas", activas);
        } catch (RuntimeException e) {
            mostrarMensaje(req, mensajeDeError(e), true);
        }
        Object pendiente = req.getSession().getAttribute(PENDIENTE);
        if (pendiente instanceof SolicitudTransaccion solicitud && solicitud.tipo() == tipo) {
            req.setAttribute("pendiente", solicitud);
        }
        req.setAttribute("tipo", tipo);
        req.setAttribute("tipos", TipoTransaccion.values());
        req.setAttribute("registrada", tomarDeSesion(req, REGISTRADA));
        Map<String, String> formulario = tomarDeSesion(req, FORMULARIO);
        req.setAttribute("formulario", formulario == null ? Map.of() : formulario);
        mostrar("transaccion", req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if ("/transaccion/registrar".equals(req.getServletPath())) {
            registrar(req, resp);
        } else {
            preparar(req, resp);
        }
    }

    private void preparar(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        TipoTransaccion tipo = "RETIRO".equals(req.getParameter("tipo")) ? TipoTransaccion.RETIRO
                : TipoTransaccion.DEPOSITO;
        String cliente = usuario(req).getCodigoCliente();
        String codigoCuenta = req.getParameter("cuenta");
        String textoImporte = req.getParameter("importe");
        try {
            BigDecimal importe = Validacion.importe(textoImporte);
            Cuenta cuenta = cuentas.cuentaDelCliente(cliente, codigoCuenta);
            if (!cuenta.isActiva()) {
                throw new OperacionRechazadaException(CodigoError.CTA_002);
            }
            if (tipo == TipoTransaccion.RETIRO && cuenta.getSaldo().compareTo(importe) < 0) {
                throw new OperacionRechazadaException(CodigoError.MOV_002);
            }
            req.getSession().setAttribute(PENDIENTE, new SolicitudTransaccion(tipo, cuenta.getCodigo(),
                    cuenta.getMoneda().getCodigoIso(), importe));
        } catch (RuntimeException e) {
            avisar(req, mensajeDeError(e), true);
            guardarFormulario(req, codigoCuenta, textoImporte);
        }
        redirigir(tipo.getRuta(), req, resp);
    }

    private void registrar(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        SolicitudTransaccion solicitud = tomarDeSesion(req, PENDIENTE);
        if (solicitud == null) {
            avisar(req, "No hay ninguna operación pendiente: es posible que ya se haya registrado. "
                    + "Revisa tus movimientos.", false);
            redirigir("/deposito", req, resp);
            return;
        }
        try {
            ResultadoTransaccion resultado = transacciones.registrar(solicitud.tipo(),
                    usuario(req).getCodigoCliente(), solicitud.cuenta(), solicitud.importe());
            req.getSession().setAttribute(REGISTRADA, resultado);
            avisar(req, solicitud.tipo().getNombreVisible() + " registrado correctamente.", false);
        } catch (RuntimeException e) {
            avisar(req, mensajeDeError(e), true);
            guardarFormulario(req, solicitud.cuenta(), solicitud.importe().toPlainString());
        }
        redirigir(solicitud.tipo().getRuta(), req, resp);
    }

    private static void guardarFormulario(HttpServletRequest req, String cuenta, String importe) {
        req.getSession().setAttribute(FORMULARIO, new java.util.HashMap<>(Map.of(
                "cuenta", cuenta == null ? "" : cuenta.trim(),
                "importe", importe == null ? "" : importe.trim())));
    }
}
