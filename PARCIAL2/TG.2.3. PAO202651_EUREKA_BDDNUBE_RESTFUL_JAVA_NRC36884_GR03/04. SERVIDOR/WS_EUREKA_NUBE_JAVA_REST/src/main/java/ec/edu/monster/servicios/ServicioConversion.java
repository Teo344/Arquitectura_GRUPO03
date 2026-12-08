package ec.edu.monster.servicios;

import ec.edu.monster.datos.CuentaDao;
import ec.edu.monster.integracion.ExchangeRateProvider;
import ec.edu.monster.integracion.FrankfurterClient;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Cuenta;
import ec.edu.monster.modelo.Estado;
import ec.edu.monster.modelo.Rol;
import ec.edu.monster.modelo.TasaCambio;
import ec.edu.monster.seguridad.ServicioAutorizacion;
import ec.edu.monster.seguridad.Sesion;
import jakarta.enterprise.context.ApplicationScoped;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Conversión de monedas con la API externa (RF-09) y equivalente de los saldos del cliente en otra
 * moneda (RF-10). Es la orquestación del mashup EN EL SERVIDOR: todos los clientes reciben el
 * mismo resultado, con el mismo redondeo y los mismos avisos.
 * <ul>
 *   <li>Monedas iguales: devuelve el importe sin llamar a la API.</li>
 *   <li>Caché por par de monedas durante 30 minutos.</li>
 *   <li>Si la API falla y hay una tasa anterior (aunque esté vencida), la usa con un aviso; si no
 *       hay ninguna, EXT-001. Una moneda mal escrita o no admitida es CNV-001.</li>
 *   <li>Los saldos convertidos se muestran SIEMPRE: si no hay tasa, la cuenta queda sin
 *       equivalente y la respuesta lleva el aviso.</li>
 * </ul>
 *
 * @author carlo
 */
@ApplicationScoped
public class ServicioConversion {

    public static final Duration VIGENCIA_CACHE = Duration.ofMinutes(30);
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Resultado de una conversión. advertencia es null si la tasa es vigente. */
    public record ResultadoConversion(BigDecimal importe, String origen, String destino, BigDecimal tasa,
            LocalDate fechaTasa, BigDecimal importeConvertido, String proveedor, boolean desdeCache,
            String advertencia) {
    }

    /** Saldo de una cuenta y su equivalente (null si no se obtuvo la tasa). */
    public record SaldoConvertido(String cuenta, String moneda, BigDecimal saldo, String monedaDestino,
            BigDecimal saldoConvertido, BigDecimal tasa) {
    }

    public record SaldosConvertidos(String monedaDestino, List<SaldoConvertido> saldos, BigDecimal total,
            String advertencia) {
    }

    private record EnCache(TasaCambio tasa, Instant obtenida) {
    }

    private static final Map<String, EnCache> CACHE = new ConcurrentHashMap<>();

    private final ExchangeRateProvider proveedor;
    private final CuentaDao cuentaDao;
    private final ServicioAutorizacion autorizacion;
    private final Clock reloj;

    public ServicioConversion() {
        this(new FrankfurterClient(), Clock.systemUTC());
    }

    /** Para pruebas: otro proveedor (por ejemplo uno caído) y otro reloj. */
    public ServicioConversion(ExchangeRateProvider proveedor, Clock reloj) {
        this.proveedor = proveedor;
        this.cuentaDao = new CuentaDao();
        this.autorizacion = new ServicioAutorizacion();
        this.reloj = reloj;
    }

    public ResultadoConversion convertir(Sesion sesion, BigDecimal importe, String monedaOrigen,
            String monedaDestino) throws ExcepcionServicio {
        autorizacion.exigir(sesion, Rol.CAJERO, Rol.CLIENTE);
        if (importe == null || importe.signum() < 0) {
            throw new ExcepcionServicio(CodigoError.MOV_001);
        }
        String origen = moneda(monedaOrigen);
        String destino = moneda(monedaDestino);
        if (origen.equals(destino)) {
            return new ResultadoConversion(importe, origen, destino, BigDecimal.ONE, LocalDate.now(reloj),
                    redondear(importe), "Misma moneda", false, null);
        }
        Tasa tasa = tasa(origen, destino);
        return new ResultadoConversion(importe, origen, destino, tasa.valor.tasa(), tasa.valor.fecha(),
                redondear(importe.multiply(tasa.valor.tasa())), tasa.valor.proveedor(), tasa.desdeCache,
                tasa.advertencia);
    }

    public SaldosConvertidos convertirSaldos(Sesion sesion, String monedaDestino) throws ExcepcionServicio {
        autorizacion.exigir(sesion, Rol.CLIENTE);
        String destino = moneda(monedaDestino);
        List<Cuenta> cuentas = Transacciones.consultar(cn -> cuentaDao.listarPorCliente(cn, sesion.codigoCliente()));
        List<SaldoConvertido> saldos = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        String advertencia = null;
        for (Cuenta cuenta : cuentas) {
            if (!Estado.esActivo(cuenta.estado())) {
                continue;
            }
            String origen = cuenta.monedaIso();
            BigDecimal tasa = null;
            if (origen.equals(destino)) {
                tasa = BigDecimal.ONE;
            } else {
                try {
                    Tasa obtenida = tasa(origen, destino);
                    tasa = obtenida.valor.tasa();
                    if (obtenida.advertencia != null) {
                        advertencia = obtenida.advertencia;
                    }
                } catch (ExcepcionServicio e) {
                    if (CodigoError.CNV_001.getCodigo().equals(e.getFaultInfo().codigo)) {
                        throw e;
                    }
                    advertencia = "No fue posible obtener la tasa " + origen + "→" + destino
                            + ": se muestran los saldos sin convertir (" + e.getFaultInfo().codigo + ")";
                }
            }
            BigDecimal convertido = tasa == null ? null : redondear(cuenta.saldo().multiply(tasa));
            if (convertido != null) {
                total = total.add(convertido);
            }
            saldos.add(new SaldoConvertido(cuenta.codigo(), origen, cuenta.saldo(), destino, convertido, tasa));
        }
        return new SaldosConvertidos(destino, saldos, total, advertencia);
    }

    private record Tasa(TasaCambio valor, boolean desdeCache, String advertencia) {
    }

    private Tasa tasa(String origen, String destino) throws ExcepcionServicio {
        String clave = origen + "→" + destino;
        EnCache guardada = CACHE.get(clave);
        Instant ahora = reloj.instant();
        if (guardada != null && guardada.obtenida().plus(VIGENCIA_CACHE).isAfter(ahora)) {
            return new Tasa(guardada.tasa(), true, null);
        }
        try {
            TasaCambio nueva = proveedor.obtenerTasa(origen, destino);
            CACHE.put(clave, new EnCache(nueva, ahora));
            return new Tasa(nueva, false, null);
        } catch (ExcepcionServicio e) {
            if (guardada != null && CodigoError.EXT_001.getCodigo().equals(e.getFaultInfo().codigo)) {
                return new Tasa(guardada.tasa(), true, "El servicio de tasas no respondió: se usa la tasa del "
                        + FECHA.format(guardada.tasa().fecha()) + " (" + CodigoError.EXT_001.getCodigo() + ")");
            }
            throw e;
        }
    }

    private static String moneda(String codigo) throws ExcepcionServicio {
        String texto = codigo == null ? "" : codigo.trim().toUpperCase(Locale.ROOT);
        if (!texto.matches("[A-Z]{3}")) {
            throw new ExcepcionServicio(CodigoError.CNV_001);
        }
        return texto;
    }

    private static BigDecimal redondear(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }

    /** Solo para pruebas: vacía la caché compartida. */
    public static void limpiarCache() {
        CACHE.clear();
    }
}
