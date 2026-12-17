package ec.edu.monster.servicios;

import ec.edu.monster.integracion.FrankfurterClient;
import ec.edu.monster.integracion.ProveedorTasas;
import ec.edu.monster.integracion.ProveedorTasas.Tasa;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Conversion;
import ec.edu.monster.modelo.Totales;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Conversión de moneda del mashup con Frankfurter v2, como en TG.2.x. Los precios están en dólares;
 * se convierten a MXN, CAD o EUR (conversion.monedas). Cada tasa se guarda conversion.minutos-cache
 * minutos; si Frankfurter no responde se usa la última tasa conocida con un aviso, y sin ninguna
 * responde EXT-001.
 *
 * @author carlo
 */
@ApplicationScoped
public class ServicioConversion {

    private record Guardada(Tasa tasa, Instant obtenida) {
    }

    private final Map<String, Guardada> cache = new ConcurrentHashMap<>();
    private final ProveedorTasas proveedor;
    private final int minutosCache;
    private final String monedaBase;
    private final List<String> monedas;

    /** Lo necesita el proxy de CDI. */
    protected ServicioConversion() {
        this((ProveedorTasas) null, 0, "", List.of());
    }

    @Inject
    public ServicioConversion(@ConfigProperty(name = "conversion.url-frankfurter") String url,
            @ConfigProperty(name = "conversion.minutos-cache", defaultValue = "30") int minutosCache,
            @ConfigProperty(name = "conversion.moneda-base", defaultValue = "USD") String monedaBase,
            @ConfigProperty(name = "conversion.monedas", defaultValue = "USD,MXN,CAD,EUR") List<String> monedas) {
        this(new FrankfurterClient(url), minutosCache, monedaBase, monedas);
    }

    /** Con un proveedor de tasas propio (las pruebas simulan Frankfurter caído). */
    public ServicioConversion(ProveedorTasas proveedor, int minutosCache, String monedaBase, List<String> monedas) {
        this.proveedor = proveedor;
        this.minutosCache = minutosCache;
        this.monedaBase = monedaBase;
        this.monedas = List.copyOf(monedas);
    }

    public String getMonedaBase() {
        return monedaBase;
    }

    public List<String> getMonedas() {
        return monedas;
    }

    public Conversion convertir(BigDecimal importe, String destino) {
        String moneda = destino == null ? "" : destino.strip().toUpperCase(Locale.ROOT);
        if (!monedas.contains(moneda)) {
            throw new ExcepcionServicio(CodigoError.CNV_001, List.of("Monedas: " + String.join(", ", monedas)));
        }
        if (moneda.equals(monedaBase)) {
            return new Conversion(monedaBase, moneda, BigDecimal.ONE, importe, importe, LocalDate.now().toString(),
                    FrankfurterClient.PROVEEDOR, null);
        }
        Guardada guardada = cache.get(moneda);
        if (guardada != null && guardada.obtenida().plus(Duration.ofMinutes(minutosCache)).isAfter(Instant.now())) {
            return conversion(moneda, importe, guardada.tasa(), null);
        }
        try {
            Tasa nueva = proveedor.obtener(monedaBase, moneda);
            cache.put(moneda, new Guardada(nueva, Instant.now()));
            return conversion(moneda, importe, nueva, null);
        } catch (ExcepcionServicio e) {
            if (guardada == null || !e.es(CodigoError.EXT_001)) {
                throw e;
            }
            return conversion(moneda, importe, guardada.tasa(),
                    "Frankfurter no respondió; se usa la última tasa conocida, del " + guardada.tasa().fecha());
        }
    }

    private Conversion conversion(String moneda, BigDecimal importe, Tasa tasa, String aviso) {
        return new Conversion(monedaBase, moneda, tasa.valor(), importe, Totales.redondear(importe.multiply(tasa.valor())), tasa.fecha(),
                FrankfurterClient.PROVEEDOR, aviso);
    }
}
