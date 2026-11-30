package ec.edu.monster.service;

import ec.edu.monster.config.Configuracion;
import ec.edu.monster.config.JpaUtil;
import ec.edu.monster.integration.ExchangeRateProvider;
import ec.edu.monster.integration.FrankfurterProvider;
import ec.edu.monster.integration.ServicioExternoException;
import ec.edu.monster.model.Cuenta;
import ec.edu.monster.model.ResultadoConversion;
import ec.edu.monster.model.SaldoConvertido;
import ec.edu.monster.model.TasaCambio;
import ec.edu.monster.repository.CuentaRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;

/**
 * Conversión monetaria (RF08 y RF09). Dueña: Persona B.
 *
 * <p><b>Firma acordada con la Persona A</b> (la usa el dashboard; no cambiarla):
 * <pre>
 *   ResultadoConversion r = new ConversionService().convertir(cuenta.getSaldo(),
 *           cuenta.getMoneda().getCodigoIso(), "USD");
 * </pre>
 *
 * <p>Reglas:
 * <ul>
 *   <li>Importe no nulo y &gt;= 0; códigos ISO 4217 de 3 letras MAYÚSCULAS.</li>
 *   <li>Monedas iguales: devuelve el mismo importe sin llamar a la API (API06).</li>
 *   <li>Caché en memoria por par de monedas, con vigencia {@code conversion.cacheMinutos}
 *       (30 por defecto), para no llamar a la API en cada recarga.</li>
 *   <li>Si la API falla y hay una tasa en caché aunque esté vencida, se usa con una
 *       advertencia. Si no hay ninguna, se lanza {@link ServicioExternoException} (API05).</li>
 *   <li>Importes redondeados a 2 decimales HALF_UP. La conversión es informativa: no cambia
 *       ningún saldo.</li>
 * </ul>
 */
public class ConversionService {

    private static final Logger LOG = Logger.getLogger(ConversionService.class.getName());
    private static final Pattern CODIGO_ISO = Pattern.compile("[A-Z]{3}");
    private static final BigDecimal IMPORTE_MAXIMO = new BigDecimal("1000000000000"); // 10^12
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Caché compartida por todas las instancias creadas con el constructor sin argumentos. */
    private static final Map<String, TasaEnCache> CACHE_COMPARTIDA = new ConcurrentHashMap<>();
    private static final ExchangeRateProvider PROVEEDOR_POR_DEFECTO = new FrankfurterProvider();

    private record TasaEnCache(TasaCambio tasa, Instant obtenida) {
    }

    private final ExchangeRateProvider proveedor;
    private final Map<String, TasaEnCache> cache;
    private final Duration vigencia;
    private final Clock reloj;
    private final CuentaRepository cuentas = new CuentaRepository();

    /** El de la aplicación: Frankfurter y caché compartida. */
    public ConversionService() {
        this(PROVEEDOR_POR_DEFECTO, CACHE_COMPARTIDA,
                Duration.ofMinutes(Long.parseLong(Configuracion.valor("conversion.cacheMinutos", "30"))),
                Clock.systemDefaultZone());
    }

    /** Con otro proveedor y una caché propia (pruebas: proveedor falso que simula la caída). */
    public ConversionService(ExchangeRateProvider proveedor) {
        this(proveedor, Duration.ofMinutes(30), Clock.systemDefaultZone());
    }

    /** Con caché propia, vigencia y reloj a elección (pruebas del vencimiento de la caché). */
    public ConversionService(ExchangeRateProvider proveedor, Duration vigencia, Clock reloj) {
        this(proveedor, new ConcurrentHashMap<>(), vigencia, reloj);
    }

    private ConversionService(ExchangeRateProvider proveedor, Map<String, TasaEnCache> cache,
            Duration vigencia, Clock reloj) {
        this.proveedor = proveedor;
        this.cache = cache;
        this.vigencia = vigencia;
        this.reloj = reloj;
    }

    /**
     * Convierte {@code importe} de {@code origen} a {@code destino}.
     *
     * @throws IllegalArgumentException                                  importe o código inválidos
     * @throws ec.edu.monster.integration.MonedaNoAdmitidaException       el proveedor no conoce la moneda
     * @throws ServicioExternoException                                  la API no respondió y no hay tasa en caché
     */
    public ResultadoConversion convertir(BigDecimal importe, String origen, String destino) {
        validarImporte(importe);
        validarCodigo(origen, "origen");
        validarCodigo(destino, "destino");
        BigDecimal original = importe.setScale(2, RoundingMode.HALF_UP);

        if (origen.equals(destino)) { // API06: sin llamar a la API
            return new ResultadoConversion(original, origen, destino, original, BigDecimal.ONE,
                    LocalDate.now(reloj), "Sin conversión", false, null);
        }

        String clave = origen + "-" + destino;
        Instant ahora = reloj.instant();
        TasaEnCache guardada = cache.get(clave);
        if (guardada != null && guardada.obtenida().plus(vigencia).isAfter(ahora)) {
            return resultado(original, guardada.tasa(), true, null);
        }
        try {
            TasaCambio tasa = proveedor.obtenerTasa(origen, destino);
            cache.put(clave, new TasaEnCache(tasa, ahora));
            return resultado(original, tasa, false, null);
        } catch (ServicioExternoException e) {
            if (guardada == null) {
                throw e;
            }
            LOG.log(Level.WARNING, "Tasa {0} sin respuesta del proveedor: se usa la de la caché", clave);
            String fecha = guardada.tasa().fecha() == null ? "una consulta anterior"
                    : FECHA.format(guardada.tasa().fecha());
            return resultado(original, guardada.tasa(), true,
                    "Se usa la tasa del " + fecha + " porque el servicio de tasas no respondió.");
        }
    }

    /**
     * Mashup MySQL + Frankfurter (INT01–INT03): saldos de las cuentas del cliente y su
     * equivalente en {@code destino}. Si la API no responde, los saldos se devuelven igual,
     * sin conversión, y {@link SaldosConvertidos#getAdvertencia()} lo explica.
     */
    public SaldosConvertidos convertirSaldos(String codigoCliente, String destino) {
        validarCodigo(destino, "destino");
        List<Cuenta> lista = JpaUtil.consultar(em -> cuentas.listarPorCliente(em, codigoCliente));
        List<SaldoConvertido> filas = new ArrayList<>();
        String advertencia = null;
        for (Cuenta cuenta : lista) {
            String moneda = cuenta.getMoneda().getCodigoIso();
            ResultadoConversion conversion = null;
            try {
                conversion = convertir(cuenta.getSaldo(), moneda, destino);
                if (conversion.isConAdvertencia() && advertencia == null) {
                    advertencia = conversion.getAdvertencia();
                }
            } catch (ServicioExternoException e) {
                advertencia = "No fue posible obtener la tasa de cambio: se muestran los saldos sin convertir.";
            }
            filas.add(new SaldoConvertido(cuenta.getCodigo(), moneda, cuenta.getSaldo(), cuenta.getEstado(),
                    conversion));
        }
        return new SaldosConvertidos(destino, filas, advertencia);
    }

    /** Resultado de {@link #convertirSaldos}. */
    public static final class SaldosConvertidos {

        private final String destino;
        private final List<SaldoConvertido> cuentas;
        private final String advertencia;

        public SaldosConvertidos(String destino, List<SaldoConvertido> cuentas, String advertencia) {
            this.destino = destino;
            this.cuentas = List.copyOf(cuentas);
            this.advertencia = advertencia;
        }

        public String getDestino() {
            return destino;
        }

        public List<SaldoConvertido> getCuentas() {
            return cuentas;
        }

        public String getAdvertencia() {
            return advertencia;
        }
    }

    private static ResultadoConversion resultado(BigDecimal original, TasaCambio tasa, boolean desdeCache,
            String advertencia) {
        BigDecimal convertido = original.multiply(tasa.tasa()).setScale(2, RoundingMode.HALF_UP);
        return new ResultadoConversion(original, tasa.origen(), tasa.destino(), convertido, tasa.tasa(),
                tasa.fecha(), tasa.proveedor(), desdeCache, advertencia);
    }

    private static void validarImporte(BigDecimal importe) {
        if (importe == null) {
            throw new IllegalArgumentException("Ingrese el importe a convertir.");
        }
        if (importe.signum() < 0) {
            throw new IllegalArgumentException("El importe no puede ser negativo.");
        }
        if (importe.compareTo(IMPORTE_MAXIMO) >= 0) {
            throw new IllegalArgumentException("El importe es demasiado grande.");
        }
    }

    private static void validarCodigo(String codigo, String cual) {
        if (codigo == null || !CODIGO_ISO.matcher(codigo).matches()) {
            throw new IllegalArgumentException("La moneda de " + cual
                    + " debe ser un código ISO de 3 letras en mayúsculas (por ejemplo USD, PEN o EUR).");
        }
    }
}
