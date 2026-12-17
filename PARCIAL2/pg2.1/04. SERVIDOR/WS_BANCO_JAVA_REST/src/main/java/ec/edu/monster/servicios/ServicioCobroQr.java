package ec.edu.monster.servicios;

import ec.edu.monster.datos.ClienteDao;
import ec.edu.monster.datos.CobroQrDao;
import ec.edu.monster.datos.CuentaDao;
import ec.edu.monster.modelo.Cliente;
import ec.edu.monster.modelo.CobroQr;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Cuenta;
import ec.edu.monster.modelo.PagoQr;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Base64;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Cobros con código QR dinámico (como el pago QR de EurekaBank v2). Quien cobra (TicketPremium) crea
 * el cobro con importe y vencimiento; el QR lleva solo una URL con un token aleatorio. El pago no
 * recibe importe: se cobra el guardado. Todo el pago es una transacción ACID que bloquea el cobro y
 * las dos cuentas (en orden, para no producir deadlocks), y la clave de idempotencia hace que un
 * reintento no cobre dos veces.
 *
 * @author carlo
 */
@ApplicationScoped
public class ServicioCobroQr {

    private static final SecureRandom ALEATORIO = new SecureRandom();

    private final CobroQrDao cobroDao = new CobroQrDao();
    private final CuentaDao cuentaDao = new CuentaDao();
    private final ClienteDao clienteDao = new ClienteDao();
    private final ServicioValidacion validacion = new ServicioValidacion();
    private final GeneradorQR generador = new GeneradorQR();

    @Inject
    @ConfigProperty(name = "qr.url-base", defaultValue = "http://localhost:8203/PagoQR")
    String urlBase;

    @Inject
    @ConfigProperty(name = "qr.minutos-vigencia-maxima", defaultValue = "60")
    int vigenciaMaxima;

    /** Contenido del QR: la página del cliente web que muestra y paga el cobro. */
    public String contenido(CobroQr cobro) {
        return urlBase.replaceAll("/+$", "") + "/" + cobro.token();
    }

    /** Crea el cobro; la misma referencia con los mismos datos devuelve el cobro ya creado. */
    public CobroQr crear(String cuentaDestino, BigDecimal importe, String concepto, String referencia, Integer minutos) {
        String cuenta = validacion.validarCodigo(cuentaDestino);
        BigDecimal valor = validacion.validarImporte(importe);
        String texto = validacion.validarTexto(concepto, 200);
        String r = validacion.validarCodigo(referencia);
        if (minutos == null || minutos < 1 || minutos > vigenciaMaxima) {
            throw new ExcepcionServicio(CodigoError.DATA_001);
        }
        try {
            return Transaccion.ejecutar(cn -> {
                CobroQr previo = cobroDao.buscarPorReferencia(cn, r);
                if (previo != null) {
                    return repetido(previo, cuenta, valor);
                }
                if (cuentaDao.buscar(cn, cuenta) == null) {
                    throw new ExcepcionServicio(CodigoError.CTA_001);
                }
                String token = nuevoToken();
                cobroDao.insertar(cn, token, cuenta, valor, texto, r, minutos);
                return cobroDao.buscar(cn, token);
            });
        } catch (Transaccion.ExcepcionDuplicado e) {
            return repetido(Transaccion.consultar(cn -> cobroDao.buscarPorReferencia(cn, r)), cuenta, valor);
        }
    }

    public CobroQr consultar(String token) {
        String t = validacion.validarCodigo(token, 64);
        return Transaccion.consultar(cn -> existente(cobroDao.buscar(cn, t)));
    }

    /** Imagen PNG del QR. */
    public byte[] imagen(String token) {
        return generador.png(contenido(consultar(token)));
    }

    /**
     * Paga el cobro desde una cuenta del cliente con esa cédula. Repetir la misma clave devuelve el
     * mismo pago; un cobro se paga una sola vez (UQ_PagosQr_Token lo garantiza en la base).
     */
    public PagoQr pagar(String token, String cuentaOrigen, String cedula, String claveIdempotencia) {
        String t = validacion.validarCodigo(token, 64);
        String cuenta = validacion.validarCodigo(cuentaOrigen);
        String c = validacion.validarCedula(cedula);
        String clave = validacion.validarCodigo(claveIdempotencia, 64);
        try {
            return Transaccion.ejecutar(cn -> {
                CobroQr cobro = existente(cobroDao.buscarBloqueando(cn, t));
                PagoQr previo = cobroDao.pagoPorClave(cn, clave);
                if (previo != null) {
                    return repetido(previo, t, cuenta);
                }
                return cobrar(cn, cobro, t, cuenta, c, clave);
            });
        } catch (Transaccion.ExcepcionDuplicado e) {
            // Otra petición pagó a la vez: si fue con la misma clave es un reintento; si no, el cobro ya está pagado
            PagoQr previo = Transaccion.consultar(cn -> cobroDao.pagoPorClave(cn, clave));
            if (previo == null) {
                throw new ExcepcionServicio(CodigoError.QR_003);
            }
            return repetido(previo, t, cuenta);
        }
    }

    /** Compensación de TicketPremium: la venta no se completó o el cobro venció. Un cobro pagado no se anula. */
    public CobroQr anular(String token) {
        String t = validacion.validarCodigo(token, 64);
        return Transaccion.ejecutar(cn -> {
            CobroQr cobro = existente(cobroDao.buscarBloqueando(cn, t));
            if (CobroQr.PAGADO.equals(cobro.estado())) {
                throw new ExcepcionServicio(CodigoError.QR_003);
            }
            if (CobroQr.PENDIENTE.equals(cobro.estado())) {
                cobroDao.marcarAnulado(cn, t);
            }
            return cobroDao.buscar(cn, t);
        });
    }

    /** El pago de un cobro (para conciliar); QR-001 si todavía no se paga. */
    public PagoQr pagoDe(String token) {
        String t = validacion.validarCodigo(token, 64);
        PagoQr pago = Transaccion.consultar(cn -> cobroDao.pagoDeCobro(cn, t));
        if (pago == null) {
            throw new ExcepcionServicio(CodigoError.QR_001);
        }
        return pago;
    }

    private PagoQr cobrar(Connection cn, CobroQr cobro, String token, String cuenta, String cedula, String clave) throws SQLException {
        if (!CobroQr.PENDIENTE.equals(cobro.estado())) {
            throw new ExcepcionServicio(CodigoError.QR_003);
        }
        if (cobro.vencido()) {
            throw new ExcepcionServicio(CodigoError.QR_002);
        }
        Cliente cliente = clienteDao.buscarPorCedula(cn, cedula);
        Cuenta origen = cuentaDao.buscar(cn, cuenta);
        if (origen == null || !origen.esDe(cliente)) {
            throw new ExcepcionServicio(CodigoError.CTA_001);
        }
        String destino = cobro.cuentaDestino();
        if (origen.numero().equals(destino)) {
            throw new ExcepcionServicio(CodigoError.QR_005);
        }
        // Bloqueo en orden de número de cuenta: dos pagos cruzados no se esperan mutuamente
        boolean origenPrimero = origen.numero().compareTo(destino) < 0;
        Cuenta primera = cuentaDao.buscarBloqueando(cn, origenPrimero ? origen.numero() : destino);
        Cuenta segunda = cuentaDao.buscarBloqueando(cn, origenPrimero ? destino : origen.numero());
        if ((origenPrimero ? primera : segunda).saldo().compareTo(cobro.importe()) < 0) {
            throw new ExcepcionServicio(CodigoError.CTA_002);
        }
        int debito = cuentaDao.registrarMovimiento(cn, origen.numero(), "PQR", cobro.importe());
        int credito = cuentaDao.registrarMovimiento(cn, destino, "CQR", cobro.importe());
        BigDecimal saldo = cuentaDao.sumar(cn, origen.numero(), cobro.importe().negate());
        cuentaDao.sumar(cn, destino, cobro.importe());
        cobroDao.marcarPagado(cn, token);
        PagoQr pago = new PagoQr(token, origen.numero(), clave, cobro.importe(), Transaccion.ahora(cn), debito, credito, saldo, false);
        cobroDao.insertarPago(cn, pago);
        return pago;
    }

    private static CobroQr existente(CobroQr cobro) {
        if (cobro == null) {
            throw new ExcepcionServicio(CodigoError.QR_001);
        }
        return cobro;
    }

    private static CobroQr repetido(CobroQr previo, String cuenta, BigDecimal importe) {
        if (previo == null || !previo.cuentaDestino().equals(cuenta) || previo.importe().compareTo(importe) != 0) {
            throw new ExcepcionServicio(CodigoError.QR_004);
        }
        return previo.comoRepetido();
    }

    private static PagoQr repetido(PagoQr previo, String token, String cuenta) {
        if (!previo.token().equals(token) || !previo.cuentaOrigen().equals(cuenta)) {
            throw new ExcepcionServicio(CodigoError.QR_004);
        }
        return previo.comoRepetido();
    }

    /** 32 bytes aleatorios en base64url (43 caracteres): imposible de adivinar. */
    private static String nuevoToken() {
        byte[] bytes = new byte[32];
        ALEATORIO.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
