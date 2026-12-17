package ec.edu.monster.pruebas;

import ec.edu.monster.integracion.FrankfurterClient;
import ec.edu.monster.integracion.ProveedorTasas;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Conversion;
import ec.edu.monster.pruebas.ClienteRestPrueba.Respuesta;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.servicios.ServicioConversion;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Prueba de la conversión de moneda: Frankfurter real, la caché, la última tasa conocida cuando el
 * servicio está caído y el recurso /api/conversion. Necesita Internet y TicketPremium desplegado.
 *
 * @author carlo
 */
public class PruebaConversion {

    private static final List<String> MONEDAS = List.of("USD", "MXN", "CAD", "EUR");

    public static void main(String[] args) {
        System.out.println("=== PruebaConversion ===");
        ClienteRestPrueba prueba = new ClienteRestPrueba();
        BigDecimal importe = new BigDecimal("202.40");

        ServicioConversion real = servicio(new FrankfurterClient("https://api.frankfurter.dev/v2/rate/"), 30);
        Conversion eur = real.convertir(importe, "EUR");
        prueba.comprobar("Frankfurter real: 202.40 USD → " + eur.convertido() + " EUR (tasa " + eur.tasa() + " del " + eur.fecha() + ")",
                eur.tasa().signum() > 0 && eur.convertido().equals(ClienteRestPrueba.redondear(importe.multiply(eur.tasa()))) && eur.aviso() == null);
        prueba.comprobar("USD a USD es tasa 1", real.convertir(BigDecimal.TEN, "usd").tasa().equals(BigDecimal.ONE));
        prueba.comprobar("una moneda no admitida (JPY) responde CNV-001", "CNV-001".equals(codigo(real, "JPY")));

        AtomicInteger llamadas = new AtomicInteger();
        AtomicBoolean caido = new AtomicBoolean();
        ProveedorTasas simulado = (origen, destino) -> {
            llamadas.incrementAndGet();
            if (caido.get()) {
                throw new ExcepcionServicio(CodigoError.EXT_001);
            }
            return new ProveedorTasas.Tasa(new BigDecimal("17.5"), "2026-12-11");
        };
        ServicioConversion conCache = servicio(simulado, 30);
        conCache.convertir(BigDecimal.TEN, "MXN");
        conCache.convertir(BigDecimal.TEN, "MXN");
        prueba.comprobar("dentro de los minutos de caché no se vuelve a llamar a Frankfurter", llamadas.get() == 1);

        ServicioConversion sinCache = servicio(simulado, 0);
        Conversion primera = sinCache.convertir(BigDecimal.valueOf(100), "MXN");
        caido.set(true);
        Conversion respaldo = sinCache.convertir(BigDecimal.valueOf(100), "MXN");
        prueba.comprobar("con Frankfurter caído usa la última tasa (1750.00 MXN) con aviso", primera.convertido().toString().equals("1750.00")
                && primera.aviso() == null && respaldo.convertido().toString().equals("1750.00") && respaldo.aviso() != null);
        prueba.comprobar("sin ninguna tasa guardada responde EXT-001", "EXT-001".equals(codigo(sinCache, "CAD")));
        prueba.comprobar("un servidor de tasas que no responde da EXT-001",
                "EXT-001".equals(codigo(servicio(new FrankfurterClient("http://127.0.0.1:9/"), 30), "EUR")));

        Respuesta r = ClienteRestPrueba.get("conversion?importe=202.40&destino=MXN", ClienteRestPrueba.login("1712345678", "cliente123"));
        prueba.comprobar("GET /api/conversion?importe=202.40&destino=MXN responde " + r.json(), r.ok()
                && ClienteRestPrueba.texto(r.datos(), "destino").equals("MXN") && ClienteRestPrueba.numero(r.datos(), "convertido").compareTo(importe) > 0);
        prueba.terminar();
    }

    private static ServicioConversion servicio(ProveedorTasas proveedor, int minutosCache) {
        return new ServicioConversion(proveedor, minutosCache, "USD", MONEDAS);
    }

    private static String codigo(ServicioConversion servicio, String destino) {
        try {
            servicio.convertir(BigDecimal.TEN, destino);
            return null;
        } catch (ExcepcionServicio e) {
            return e.getCodigo();
        }
    }
}
