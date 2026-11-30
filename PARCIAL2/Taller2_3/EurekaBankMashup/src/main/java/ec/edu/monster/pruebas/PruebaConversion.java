package ec.edu.monster.pruebas;

import ec.edu.monster.config.Configuracion;
import ec.edu.monster.config.JpaUtil;
import ec.edu.monster.integration.ExchangeRateProvider;
import ec.edu.monster.integration.FrankfurterClient;
import ec.edu.monster.integration.FrankfurterProvider;
import ec.edu.monster.integration.MonedaNoAdmitidaException;
import ec.edu.monster.integration.ServicioExternoException;
import ec.edu.monster.model.ResultadoConversion;
import ec.edu.monster.model.SaldoConvertido;
import ec.edu.monster.model.TasaCambio;
import ec.edu.monster.service.ConversionService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

/**
 * Pruebas del servicio REST de conversión (API01–API06) y de la integración del mashup
 * (INT01–INT04). Clase con main(), sin framework, igual que PruebaConexion.
 *
 * <pre>
 *   mvn -q compile exec:java -Dexec.mainClass=ec.edu.monster.pruebas.PruebaConversion
 *   mvn -q compile exec:java -Dexec.mainClass=ec.edu.monster.pruebas.PruebaConversion -Dexec.args=--sin-bd
 *   (o "Run File" en el IDE)
 * </pre>
 *
 * API01–API04 llaman a la API real (necesitan internet). API05 e INT03 usan un proveedor falso
 * o una URL inválida para simular la caída sin cortar la red. INT01–INT03 leen los saldos del
 * cliente 00005 de la base de db.properties ({@code --sin-bd} las omite).
 */
public final class PruebaConversion {

    private static int fallas;

    private PruebaConversion() {
    }

    public static void main(String[] args) {
        boolean conBaseDatos = args.length == 0 || !"--sin-bd".equals(args[0]);
        ConversionService real = new ConversionService();

        System.out.println("== Servicio REST Frankfurter ==");
        caso("API01 USD→EUR obtiene tasa", () -> {
            ResultadoConversion r = real.convertir(BigDecimal.ONE, "USD", "EUR");
            System.out.println("      1 USD = " + r.getTasa() + " EUR, fecha " + r.getFecha() + ", " + r.getProveedor());
            return r.getTasa().signum() > 0 && r.getFecha() != null;
        });
        caso("API02 EUR→USD obtiene tasa", () -> {
            ResultadoConversion r = real.convertir(BigDecimal.ONE, "EUR", "USD");
            System.out.println("      1 EUR = " + r.getTasa() + " USD");
            return r.getTasa().signum() > 0;
        });
        caso("API03 100 USD→EUR = 100 × tasa (2 decimales)", () -> {
            ResultadoConversion r = real.convertir(new BigDecimal("100"), "USD", "EUR");
            BigDecimal esperado = new BigDecimal("100").multiply(r.getTasa()).setScale(2, RoundingMode.HALF_UP);
            System.out.println("      100 USD = " + r.getImporteConvertido() + " EUR");
            return r.getImporteConvertido().equals(esperado) && r.getImporteConvertido().scale() == 2;
        });
        caso("API03b USD→PEN (moneda de EurekaBank, solo en la v2)", () -> {
            ResultadoConversion r = real.convertir(new BigDecimal("100"), "USD", "PEN");
            System.out.println("      100 USD = " + r.getImporteConvertido() + " PEN");
            return r.getImporteConvertido().signum() > 0;
        });
        caso("API04 moneda no admitida (XYZ) → error controlado", () -> {
            try {
                real.convertir(new BigDecimal("100"), "USD", "XYZ");
                return false;
            } catch (MonedaNoAdmitidaException e) {
                System.out.println("      Mensaje: " + e.getMessage());
                return e.getMessage().contains("XYZ");
            }
        });
        caso("API04b código en minúsculas (usd) → error controlado", () -> {
            try {
                real.convertir(new BigDecimal("100"), "usd", "EUR");
                return false;
            } catch (IllegalArgumentException e) {
                System.out.println("      Mensaje: " + e.getMessage());
                return true;
            }
        });
        caso("API05 API caída (proveedor falso) → servicio externo no disponible", () -> {
            ConversionService caido = new ConversionService(new ProveedorCaido());
            try {
                caido.convertir(new BigDecimal("100"), "USD", "EUR");
                return false;
            } catch (ServicioExternoException e) {
                System.out.println("      Mensaje: " + e.getMessage());
                return e.getMessage().contains("no está disponible");
            }
        });
        caso("API06 monedas iguales → mismo importe, sin llamar a la API", () -> {
            ProveedorContador contador = new ProveedorContador(new ProveedorCaido());
            ResultadoConversion r = new ConversionService(contador).convertir(new BigDecimal("250"), "USD", "USD");
            return r.getImporteConvertido().equals(new BigDecimal("250.00")) && contador.llamadas.get() == 0;
        });

        System.out.println("== Reglas del servicio ==");
        caso("Importe negativo → rechazado", () -> rechaza(() -> real.convertir(new BigDecimal("-1"), "USD", "EUR")));
        caso("Importe nulo → rechazado", () -> rechaza(() -> real.convertir(null, "USD", "EUR")));
        caso("Importe 0 → 0.00", () -> new ConversionService(new ProveedorFijo("0.9"))
                .convertir(BigDecimal.ZERO, "USD", "EUR").getImporteConvertido().equals(new BigDecimal("0.00")));
        caso("Redondeo HALF_UP: 10 × 0.12345 = 1.23 y 10 × 0.1235 = 1.24", () -> {
            BigDecimal a = new ConversionService(new ProveedorFijo("0.12345")).convertir(BigDecimal.TEN, "USD", "EUR").getImporteConvertido();
            BigDecimal b = new ConversionService(new ProveedorFijo("0.1235")).convertir(BigDecimal.TEN, "USD", "EUR").getImporteConvertido();
            return a.equals(new BigDecimal("1.23")) && b.equals(new BigDecimal("1.24"));
        });
        caso("Caché: la segunda consulta no llama a la API", () -> {
            ProveedorContador contador = new ProveedorContador(new ProveedorFijo("3.5"));
            ConversionService s = new ConversionService(contador);
            ResultadoConversion primera = s.convertir(BigDecimal.ONE, "USD", "PEN");
            ResultadoConversion segunda = s.convertir(BigDecimal.TEN, "USD", "PEN");
            return !primera.isDesdeCache() && segunda.isDesdeCache() && contador.llamadas.get() == 1;
        });
        caso("Caché vencida + API caída → usa la tasa anterior con advertencia", () -> {
            RelojMovible reloj = new RelojMovible();
            ProveedorQueCae proveedor = new ProveedorQueCae();
            ConversionService s = new ConversionService(proveedor, Duration.ofMinutes(30), reloj);
            s.convertir(BigDecimal.ONE, "USD", "PEN");
            reloj.avanzar(Duration.ofHours(2));
            proveedor.caido = true;
            ResultadoConversion r = s.convertir(new BigDecimal("100"), "USD", "PEN");
            System.out.println("      Advertencia: " + r.getAdvertencia());
            return r.isConAdvertencia() && r.getImporteConvertido().equals(new BigDecimal("350.00"));
        });

        System.out.println("== Integración del mashup ==");
        caso("INT03 FrankfurterClient con URL inválida → ServicioExternoException", () -> {
            ConversionService sinRed = new ConversionService(
                    new FrankfurterProvider(new FrankfurterClient("http://127.0.0.1:9/v2")));
            try {
                sinRed.convertir(BigDecimal.ONE, "USD", "EUR");
                return false;
            } catch (ServicioExternoException e) {
                return true;
            }
        });
        caso("INT04 el resultado trae la fecha de referencia de la tasa", () -> {
            LocalDate fecha = real.convertir(BigDecimal.ONE, "USD", "PEN").getFecha();
            System.out.println("      Fecha de la tasa USD→PEN: " + fecha);
            return fecha != null && !fecha.isAfter(LocalDate.now().plusDays(1));
        });

        if (conBaseDatos) {
            System.out.println("Base de datos: " + Configuracion.urlSinCredenciales());
            try {
                caso("INT01/INT02 saldos de MySQL (00005) + tasa → saldo convertido", () -> {
                    ConversionService.SaldosConvertidos s = real.convertirSaldos("00005", "EUR");
                    for (SaldoConvertido f : s.getCuentas()) {
                        System.out.printf("      %s  %s %s  ≈ EUR %s%n", f.getCodigoCuenta(), f.getMoneda(), f.getSaldo(),
                                f.isConvertido() ? f.getConversion().getImporteConvertido() : "-");
                    }
                    return !s.getCuentas().isEmpty() && s.getCuentas().stream().allMatch(SaldoConvertido::isConvertido)
                            && s.getAdvertencia() == null;
                });
                caso("INT03 API caída → saldos visibles y advertencia", () -> {
                    ConversionService.SaldosConvertidos s = new ConversionService(new ProveedorCaido())
                            .convertirSaldos("00005", "EUR");
                    System.out.println("      Advertencia: " + s.getAdvertencia());
                    return !s.getCuentas().isEmpty() && s.getCuentas().get(0).getSaldo() != null
                            && s.getAdvertencia() != null;
                });
            } finally {
                JpaUtil.cerrar();
            }
        } else {
            System.out.println("[OMITIDA] INT01–INT03 con base de datos (--sin-bd)");
        }

        System.out.println(fallas == 0 ? "PRUEBA APROBADA" : "PRUEBA FALLIDA: " + fallas + " caso(s)");
        if (fallas > 0) {
            System.exit(1);
        }
    }

    private static void caso(String nombre, Supplier<Boolean> prueba) {
        boolean ok;
        try {
            ok = prueba.get();
        } catch (RuntimeException e) {
            System.out.println("      Excepción: " + e.getClass().getSimpleName() + ": " + e.getMessage());
            ok = false;
        }
        System.out.println((ok ? "[OK]    " : "[FALLA] ") + nombre);
        if (!ok) {
            fallas++;
        }
    }

    private static boolean rechaza(Runnable accion) {
        try {
            accion.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    /** Simula que la API no responde (API05, INT03). */
    private static final class ProveedorCaido implements ExchangeRateProvider {
        @Override
        public TasaCambio obtenerTasa(String origen, String destino) {
            throw new ServicioExternoException();
        }
    }

    private static final class ProveedorFijo implements ExchangeRateProvider {
        private final BigDecimal tasa;

        ProveedorFijo(String tasa) {
            this.tasa = new BigDecimal(tasa);
        }

        @Override
        public TasaCambio obtenerTasa(String origen, String destino) {
            return new TasaCambio(origen, destino, tasa, LocalDate.of(2026, 11, 30), "Fijo");
        }
    }

    private static final class ProveedorContador implements ExchangeRateProvider {
        private final ExchangeRateProvider real;
        private final AtomicInteger llamadas = new AtomicInteger();

        ProveedorContador(ExchangeRateProvider real) {
            this.real = real;
        }

        @Override
        public TasaCambio obtenerTasa(String origen, String destino) {
            llamadas.incrementAndGet();
            return real.obtenerTasa(origen, destino);
        }
    }

    /** Responde 3.5 hasta que se marca como caído. */
    private static final class ProveedorQueCae implements ExchangeRateProvider {
        private boolean caido;

        @Override
        public TasaCambio obtenerTasa(String origen, String destino) {
            if (caido) {
                throw new ServicioExternoException();
            }
            return new TasaCambio(origen, destino, new BigDecimal("3.5"), LocalDate.of(2026, 11, 30), "Prueba");
        }
    }

    private static final class RelojMovible extends Clock {
        private Instant ahora = Instant.parse("2026-11-30T12:00:00Z");

        void avanzar(Duration tiempo) {
            ahora = ahora.plus(tiempo);
        }

        @Override
        public ZoneId getZone() {
            return ZoneId.of("America/Guayaquil");
        }

        @Override
        public Clock withZone(ZoneId zona) {
            return this;
        }

        @Override
        public Instant instant() {
            return ahora;
        }
    }
}
