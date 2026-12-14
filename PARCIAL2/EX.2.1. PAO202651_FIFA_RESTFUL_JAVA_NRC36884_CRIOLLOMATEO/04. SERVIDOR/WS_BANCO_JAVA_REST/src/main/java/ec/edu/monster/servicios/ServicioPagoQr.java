package ec.edu.monster.servicios;

import ec.edu.monster.datos.CobroQrDao;
import ec.edu.monster.datos.ConexionBD;
import ec.edu.monster.datos.CuentaDao;
import ec.edu.monster.datos.MovimientoDao;
import ec.edu.monster.modelo.CobroQr;
import ec.edu.monster.modelo.CodigoError;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Pago con QR dinámico (mismo diseño del Taller 2.3): el comercio crea un
 * cobro por compra; el cliente lo paga desde su cuenta. El débito al cliente y
 * el crédito al comercio van en una sola transacción, con las dos cuentas
 * bloqueadas en orden fijo (evita interbloqueos) y clave de idempotencia (un
 * doble envío no cobra dos veces).
 *
 * @author Mateo Criollo
 */
@ApplicationScoped
public class ServicioPagoQr {

    @Inject
    private CobroQrDao cobroDao;
    @Inject
    private CuentaDao cuentaDao;
    @Inject
    private MovimientoDao movimientoDao;

    @Inject
    @ConfigProperty(name = "qr.minutosVigencia")
    private int minutosVigencia;

    private final ConexionBD bd = ConexionBD.getInstancia();

    /**
     * Crea el cobro. Si la referencia (factura) ya tiene uno pendiente y vigente
     * se devuelve el mismo; si venció se renueva con un token nuevo.
     */
    public CobroQr crear(String establecimientoEntrada, String referenciaEntrada, BigDecimal montoEntrada)
            throws ExcepcionServicio {
        String establecimiento = ServicioValidacion.texto(establecimientoEntrada, "establecimiento", 20);
        String referencia = ServicioValidacion.texto(referenciaEntrada, "referencia", 50);
        BigDecimal monto = ServicioValidacion.monto(montoEntrada);
        return bd.transaccion(cn -> {
            if (cobroDao.cuentaEstablecimiento(cn, establecimiento).isEmpty()) {
                throw new ExcepcionServicio(CodigoError.EST_001);
            }
            LocalDateTime expira = LocalDateTime.now().plusMinutes(minutosVigencia);
            Optional<CobroQrDao.Fila> existente = cobroDao.porReferencia(cn, establecimiento, referencia);
            if (existente.isEmpty()) {
                String token = UUID.randomUUID().toString();
                cobroDao.insertar(cn, token, establecimiento, referencia, monto, expira);
                return buscar(cn, token, false).cobro();
            }
            CobroQr cobro = existente.get().cobro();
            if ("PAGADO".equals(cobro.estado()) || ("PENDIENTE".equals(cobro.estado()) && !vencido(cobro))) {
                return cobro;
            }
            String nuevo = UUID.randomUUID().toString();
            cobroDao.renovar(cn, cobro.token(), nuevo, monto, expira);
            return buscar(cn, nuevo, false).cobro();
        });
    }

    /**
     * Consulta; un cobro pendiente que ya venció se informa como EXPIRADO.
     */
    public CobroQr consultar(String token) throws ExcepcionServicio {
        validarToken(token);
        return bd.transaccion(cn -> {
            CobroQr cobro = buscar(cn, token, false).cobro();
            if ("PENDIENTE".equals(cobro.estado()) && vencido(cobro)) {
                cobroDao.marcarExpirado(cn, token);
                return buscar(cn, token, false).cobro();
            }
            return cobro;
        });
    }

    public CobroQr pagar(String token, String cedulaEntrada, String cuentaEntrada, String claveEntrada)
            throws ExcepcionServicio {
        validarToken(token);
        String cedula = ServicioValidacion.cedula(cedulaEntrada);
        String cuenta = ServicioValidacion.texto(cuentaEntrada, "cuenta", 50);
        String clave = ServicioValidacion.texto(claveEntrada, "claveIdempotencia", 64);
        return bd.transaccion(cn -> {
            CobroQrDao.Fila fila = buscar(cn, token, true);
            CobroQr cobro = fila.cobro();
            if ("PAGADO".equals(cobro.estado())) {
                if (clave.equals(fila.claveIdempotencia())) {
                    return cobro;   // reintento del mismo pago: se responde igual, sin cobrar otra vez
                }
                throw new ExcepcionServicio(CodigoError.QR_002);
            }
            if (!"PENDIENTE".equals(cobro.estado()) || vencido(cobro)) {
                cobroDao.marcarExpirado(cn, token);
                return expirado(cn);
            }
            String cuentaComercio = cobroDao.cuentaEstablecimiento(cn, cobro.establecimiento()).orElseThrow();
            if (cuenta.equals(cuentaComercio)) {
                throw new ExcepcionServicio(CodigoError.CTA_001);
            }
            // Orden fijo de bloqueo: primero la cuenta con número menor
            Optional<BigDecimal> saldo;
            if (cuenta.compareTo(cuentaComercio) < 0) {
                saldo = cuentaDao.bloquearSaldo(cn, cuenta, cedula);
                cuentaDao.bloquear(cn, cuentaComercio);
            } else {
                cuentaDao.bloquear(cn, cuentaComercio);
                saldo = cuentaDao.bloquearSaldo(cn, cuenta, cedula);
            }
            if (saldo.isEmpty()) {
                throw new ExcepcionServicio(CodigoError.CTA_001);
            }
            if (saldo.get().compareTo(cobro.monto()) < 0) {
                throw new ExcepcionServicio(CodigoError.CTA_002, "Saldo insuficiente: la cuenta tiene "
                        + saldo.get() + " y el cobro es de " + cobro.monto());
            }
            cuentaDao.moverSaldo(cn, cuenta, cobro.monto().negate());
            cuentaDao.moverSaldo(cn, cuentaComercio, cobro.monto());
            int debito = movimientoDao.insertar(cn, cuenta, "PAGO_QR", cobro.monto());
            int credito = movimientoDao.insertar(cn, cuentaComercio, "COBRO_QR", cobro.monto());
            cobroDao.marcarPagado(cn, token, cuenta, debito, credito, clave);
            return buscar(cn, token, false).cobro();
        });
    }

    /**
     * El cambio a EXPIRADO debe quedar guardado aunque se responda con error:
     * se confirma antes de lanzar QR-003.
     */
    private static CobroQr expirado(Connection cn) throws SQLException, ExcepcionServicio {
        cn.commit();
        throw new ExcepcionServicio(CodigoError.QR_003);
    }

    private CobroQrDao.Fila buscar(Connection cn, String token, boolean bloquear)
            throws SQLException, ExcepcionServicio {
        return cobroDao.buscar(cn, token, bloquear).orElseThrow(() -> new ExcepcionServicio(CodigoError.QR_001));
    }

    private static boolean vencido(CobroQr cobro) {
        return LocalDateTime.now().isAfter(cobro.fechaExpiracion());
    }

    private static void validarToken(String token) throws ExcepcionServicio {
        try {
            UUID.fromString(token);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new ExcepcionServicio(CodigoError.QR_001);
        }
    }
}
