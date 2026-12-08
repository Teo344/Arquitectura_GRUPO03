package ec.edu.monster.servicios;

import ec.edu.monster.datos.ComercioDao;
import ec.edu.monster.datos.CuentaDao;
import ec.edu.monster.datos.MovimientoDao;
import ec.edu.monster.datos.PagoDao;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.CodigoQR;
import ec.edu.monster.modelo.Cuenta;
import ec.edu.monster.modelo.Establecimiento;
import ec.edu.monster.modelo.Estado;
import ec.edu.monster.modelo.Pago;
import ec.edu.monster.modelo.Rol;
import ec.edu.monster.modelo.TipoMovimiento;
import ec.edu.monster.seguridad.ServicioAutorizacion;
import ec.edu.monster.seguridad.Sesion;
import jakarta.enterprise.context.ApplicationScoped;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Pago con código QR (RF-15 a RF-19).
 *
 * <p><b>pagarQR es UNA transacción JDBC</b> (todo o nada):
 * <ol>
 *   <li>Idempotencia: si ya existe un pago con esa clave, devuelve el MISMO comprobante y no cobra
 *       otra vez (doble clic, reintento). La columna es UNIQUE: si dos envíos chocan, el segundo
 *       lee el pago del primero.</li>
 *   <li>QR: existe (QR-001), activo y vigente (QR-002); comercio activo (QR-003).</li>
 *   <li>Cuenta origen: del cliente (CTA-001), distinta de la del comercio (MOV-003).</li>
 *   <li>Bloquea las DOS cuentas con FOR UPDATE en orden de código (sin interbloqueos).</li>
 *   <li>Cuentas activas (CTA-002), misma moneda (MOV-004), saldo suficiente (MOV-002).</li>
 *   <li>Movimiento 011 (débito) en la cuenta del cliente y 012 (crédito) en la del comercio, con
 *       sus contadores; actualiza los dos saldos e inserta el pago COMPLETADO.</li>
 * </ol>
 * Cualquier error en cualquier paso hace rollback de todo, incluido un débito ya registrado.
 *
 * @author carlo
 */
@ApplicationScoped
public class ServicioPagoQR {

    private static final Pattern UUID = Pattern.compile(
            "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");
    private static final DateTimeFormatter DIA = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final String LETRAS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom ALEATORIO = new SecureRandom();

    /** QR leído y su comercio, para mostrar antes de confirmar el pago. */
    public record ComercioValidado(CodigoQR qr, Establecimiento establecimiento) {
    }

    /** Cobros COMPLETADOS acumulados de un establecimiento. */
    public record TotalComercio(Establecimiento establecimiento, int cantidad, BigDecimal total) {
    }

    /** Cobros recibidos: totales por establecimiento y el detalle (más reciente primero). */
    public record ResumenCobros(List<TotalComercio> establecimientos, List<Pago> pagos, int cantidad,
            BigDecimal total) {
    }

    private final PagoDao pagoDao = new PagoDao();
    private final ComercioDao comercioDao = new ComercioDao();
    private final CuentaDao cuentaDao = new CuentaDao();
    private final MovimientoDao movimientoDao = new MovimientoDao();
    private final ServicioValidacion validacion = new ServicioValidacion();
    private final ServicioAutorizacion autorizacion = new ServicioAutorizacion();
    private final Runnable puntoDeFalla;

    public ServicioPagoQR() {
        this(() -> { });
    }

    /** Solo para pruebas (QR14): se ejecuta después del débito y antes del crédito. */
    public ServicioPagoQR(Runnable puntoDeFalla) {
        this.puntoDeFalla = puntoDeFalla;
    }

    /** Acepta "EUREKABANK|PAY|&lt;uuid&gt;" o solo el UUID. */
    public ComercioValidado validarQR(Sesion sesion, String contenido) throws ExcepcionServicio {
        autorizacion.exigir(sesion, Rol.CLIENTE);
        String token = token(contenido);
        return Transacciones.consultar(cn -> comercioDe(cn, token));
    }

    public Pago pagarQR(Sesion sesion, String contenido, String cuentaOrigen, BigDecimal importe,
            String claveIdempotencia) throws ExcepcionServicio {
        autorizacion.exigir(sesion, Rol.CLIENTE);
        String token = token(contenido);
        String origen = validacion.validarCuenta(cuentaOrigen);
        validacion.validarImporte(importe);
        String clave = claveIdempotencia == null ? "" : claveIdempotencia.trim().toLowerCase(Locale.ROOT);
        if (!UUID.matcher(clave).matches()) {
            throw new ExcepcionServicio(CodigoError.DATA_001);
        }
        try {
            return Transacciones.enTransaccion(cn -> {
                Optional<Pago> previo = pagoDao.buscarPorClave(cn, clave);
                if (previo.isPresent()) {
                    return delMismoCliente(previo.get(), sesion);
                }
                ComercioValidado validado = comercioDe(cn, token);
                Establecimiento comercio = validado.establecimiento();
                autorizacion.exigirCuentaPropia(cn, sesion, origen);
                String destino = comercio.cuentaReceptora();
                if (origen.equals(destino)) {
                    throw new ExcepcionServicio(CodigoError.MOV_003);
                }
                boolean origenPrimero = origen.compareTo(destino) < 0;
                Cuenta primera = bloquear(cn, origenPrimero ? origen : destino);
                Cuenta segunda = bloquear(cn, origenPrimero ? destino : origen);
                Cuenta cuentaOrigen1 = origenPrimero ? primera : segunda;
                Cuenta cuentaComercio = origenPrimero ? segunda : primera;
                if (!Estado.esActivo(cuentaOrigen1.estado())) {
                    throw new ExcepcionServicio(CodigoError.CTA_002);
                }
                if (!Estado.esActivo(cuentaComercio.estado())) {
                    throw new ExcepcionServicio(CodigoError.QR_003);
                }
                if (!cuentaOrigen1.codigoMoneda().equals(cuentaComercio.codigoMoneda())) {
                    throw new ExcepcionServicio(CodigoError.MOV_004);
                }
                if (cuentaOrigen1.saldo().compareTo(importe) < 0) {
                    throw new ExcepcionServicio(CodigoError.MOV_002);
                }
                BigDecimal saldoComercio = cuentaComercio.saldo().add(importe);
                validacion.validarMaximo(saldoComercio);

                int movDebito = cuentaOrigen1.contador() + 1;
                cuentaDao.actualizar(cn, origen, cuentaOrigen1.saldo().subtract(importe), movDebito);
                movimientoDao.insertar(cn, origen, movDebito, sesion.codigoEmpleado(), TipoMovimiento.PAGO_QR,
                        importe, destino);

                puntoDeFalla.run();

                int movCredito = cuentaComercio.contador() + 1;
                cuentaDao.actualizar(cn, destino, saldoComercio, movCredito);
                movimientoDao.insertar(cn, destino, movCredito, sesion.codigoEmpleado(), TipoMovimiento.COBRO_QR,
                        importe, origen);

                pagoDao.insertar(cn, nuevaReferencia(cn), sesion.codigoCliente(), origen, comercio.id(),
                        validado.qr().id(), importe, cuentaOrigen1.monedaIso(), clave, movDebito, movCredito);
                return pagoDao.buscarPorClave(cn, clave).orElseThrow();
            });
        } catch (ExcepcionServicio e) {
            // Dos envíos simultáneos con la misma clave: el segundo choca con el UNIQUE (SYS-001).
            if (CodigoError.SYS_001.getCodigo().equals(e.getFaultInfo().codigo)) {
                Optional<Pago> ganador = Transacciones.consultar(cn -> pagoDao.buscarPorClave(cn, clave));
                if (ganador.isPresent()) {
                    return delMismoCliente(ganador.get(), sesion);
                }
            }
            throw e;
        }
    }

    /** Comprobante: solo el cliente que hizo el pago (otro cliente recibe CTA-001, como si no existiera). */
    public Pago consultarComprobante(Sesion sesion, String referencia) throws ExcepcionServicio {
        autorizacion.exigir(sesion, Rol.CLIENTE);
        if (referencia == null || referencia.isBlank() || referencia.length() > 50) {
            throw new ExcepcionServicio(CodigoError.DATA_001);
        }
        return Transacciones.consultar(cn -> pagoDao.buscarPorReferencia(cn, referencia.trim()))
                .filter(p -> p.codigoCliente().equals(sesion.codigoCliente()))
                .orElseThrow(() -> new ExcepcionServicio(CodigoError.CTA_001));
    }

    public List<Pago> historialPagos(Sesion sesion) throws ExcepcionServicio {
        autorizacion.exigir(sesion, Rol.CLIENTE);
        return Transacciones.consultar(cn -> pagoDao.listarDeCliente(cn, sesion.codigoCliente()));
    }

    /**
     * Cobros recibidos: el CAJERO ve todos los comercios; un CLIENTE, solo los comercios cuya
     * cuenta receptora es suya (sin comercios: lista vacía).
     */
    public ResumenCobros cobrosRecibidos(Sesion sesion) throws ExcepcionServicio {
        autorizacion.exigir(sesion, Rol.CAJERO, Rol.CLIENTE);
        return Transacciones.consultar(cn -> {
            List<Establecimiento> comercios = sesion.esCajero() ? comercioDao.listar(cn)
                    : comercioDao.listarDeCliente(cn, sesion.codigoCliente());
            List<Pago> pagos = sesion.esCajero() ? pagoDao.listarTodos(cn)
                    : pagoDao.listarRecibidosPor(cn, sesion.codigoCliente());
            Map<Long, int[]> cantidades = new LinkedHashMap<>();
            Map<Long, BigDecimal> totales = new LinkedHashMap<>();
            int cantidad = 0;
            BigDecimal total = BigDecimal.ZERO;
            for (Pago pago : pagos) {
                if ("COMPLETADO".equals(pago.estado())) {
                    cantidades.computeIfAbsent(pago.idEstablecimiento(), id -> new int[1])[0]++;
                    totales.merge(pago.idEstablecimiento(), pago.importe(), BigDecimal::add);
                    cantidad++;
                    total = total.add(pago.importe());
                }
            }
            List<TotalComercio> resumen = new ArrayList<>();
            for (Establecimiento e : comercios) {
                int[] n = cantidades.get(e.id());
                resumen.add(new TotalComercio(e, n == null ? 0 : n[0], totales.getOrDefault(e.id(), BigDecimal.ZERO)));
            }
            return new ResumenCobros(resumen, pagos, cantidad, total);
        });
    }

    private ComercioValidado comercioDe(Connection cn, String token) throws SQLException, ExcepcionServicio {
        CodigoQR qr = comercioDao.buscarQRPorToken(cn, token)
                .orElseThrow(() -> new ExcepcionServicio(CodigoError.QR_001));
        if (!qr.activo() || qr.expirado()) {
            throw new ExcepcionServicio(CodigoError.QR_002);
        }
        Establecimiento comercio = comercioDao.buscar(cn, qr.idEstablecimiento())
                .orElseThrow(() -> new ExcepcionServicio(CodigoError.QR_001));
        if (!comercio.activo()) {
            throw new ExcepcionServicio(CodigoError.QR_003);
        }
        return new ComercioValidado(qr, comercio);
    }

    private Cuenta bloquear(Connection cn, String codigo) throws SQLException, ExcepcionServicio {
        return cuentaDao.bloquear(cn, codigo).orElseThrow(() -> new ExcepcionServicio(CodigoError.CTA_001));
    }

    private static Pago delMismoCliente(Pago pago, Sesion sesion) throws ExcepcionServicio {
        if (!pago.codigoCliente().equals(sesion.codigoCliente())) {
            throw new ExcepcionServicio(CodigoError.DATA_001);
        }
        return pago;
    }

    /** PQR-yyyyMMdd-XXXXXX, único. */
    private String nuevaReferencia(Connection cn) throws SQLException {
        String referencia;
        do {
            StringBuilder sufijo = new StringBuilder();
            for (int i = 0; i < 6; i++) {
                sufijo.append(LETRAS.charAt(ALEATORIO.nextInt(LETRAS.length())));
            }
            referencia = "PQR-" + DIA.format(LocalDate.now()) + "-" + sufijo;
        } while (pagoDao.existeReferencia(cn, referencia));
        return referencia;
    }

    /** Token en minúsculas a partir del contenido del QR o del UUID pegado; QR-001 si no es válido. */
    static String token(String contenido) throws ExcepcionServicio {
        String texto = contenido == null ? "" : contenido.trim();
        if (texto.toUpperCase(Locale.ROOT).startsWith(CodigoQR.PREFIJO)) {
            texto = texto.substring(CodigoQR.PREFIJO.length()).trim();
        }
        texto = texto.toLowerCase(Locale.ROOT);
        if (!UUID.matcher(texto).matches()) {
            throw new ExcepcionServicio(CodigoError.QR_001);
        }
        return texto;
    }
}
