package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.ClienteRestPrueba.CLAVE;
import static ec.edu.monster.pruebas.ClienteRestPrueba.get;
import static ec.edu.monster.pruebas.ClienteRestPrueba.token;

import ec.edu.monster.integracion.ExchangeRateProvider;
import ec.edu.monster.integracion.FrankfurterClient;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Rol;
import ec.edu.monster.modelo.TasaCambio;
import ec.edu.monster.pruebas.ClienteRestPrueba.Respuesta;
import ec.edu.monster.seguridad.Sesion;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.servicios.ServicioConversion;
import ec.edu.monster.servicios.ServicioConversion.ResultadoConversion;
import ec.edu.monster.servicios.ServicioConversion.SaldosConvertidos;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;

/**
 * RF-09 y RF-10 (casos API01-06 e INT01-04 del taller): primero por REST contra el servidor
 * desplegado y la API real de Frankfurter (necesita internet); después el servicio directo con un
 * proveedor caído, para comprobar EXT-001 y el uso de la tasa anterior con aviso.
 *
 * @author carlo
 */
public class PruebaConversionREST {

    public static void main(String[] args) throws Exception {
        System.out.println("=== PruebaConversionREST ===");
        ClienteRestPrueba p = new ClienteRestPrueba();
        String cliente = token("CLIENTE", "juan", CLAVE);
        String cajero = token("CAJERO", "MONSTER", CLAVE);

        System.out.println("-- Por REST (API real) --");
        Respuesta usdEur = get(cajero, "conversion?importe=100&origen=USD&destino=EUR");
        p.esperar("API01/API03 cajero: 100 USD -> EUR", "OK-000", usdEur);
        p.comprobar("trae la tasa, su fecha (INT04) y el importe convertido", usdEur.texto("conversion.tasa") != null
                && usdEur.texto("conversion.fechaTasa") != null && usdEur.texto("conversion.importeConvertido") != null);
        p.esperar("API02 cliente: EUR -> USD", "OK-000", get(cliente, "conversion?importe=50&origen=EUR&destino=USD"));
        p.esperar("USD -> PEN (soles de EurekaBank)", "OK-000",
                get(cliente, "conversion?importe=100&origen=usd&destino=pen"));
        p.esperar("API04 moneda no admitida XYZ", "CNV-001",
                get(cliente, "conversion?importe=100&origen=USD&destino=XYZ"));
        p.esperar("moneda mal escrita (DOLAR)", "CNV-001",
                get(cliente, "conversion?importe=100&origen=DOLAR&destino=EUR"));
        Respuesta iguales = get(cliente, "conversion?importe=250&origen=USD&destino=USD");
        p.comprobar("API06 monedas iguales devuelve el mismo importe",
                new BigDecimal("250.00").compareTo(new BigDecimal(iguales.texto("conversion.importeConvertido"))) == 0);
        p.esperar("importe negativo", "MOV-001", get(cliente, "conversion?importe=-1&origen=USD&destino=EUR"));
        p.esperar("importe que no es número", "DATA-001", get(cliente, "conversion?importe=abc&origen=USD&destino=EUR"));
        Respuesta saldos = get(cliente, "conversion/saldos?destino=EUR");
        p.esperar("INT01/INT02 saldos de juan en EUR", "OK-000", saldos);
        p.comprobar("sus 3 cuentas activas convertidas y el total", saldos.tamano("saldosConvertidos") == 3
                && saldos.texto("totalConvertido") != null);

        System.out.println("-- Servicio directo con el proveedor caído --");
        Sesion juan = new Sesion("9999", "juan", "JUAN PEREZ GOMEZ", null, null, 0, Rol.CLIENTE, "00023");
        ServicioConversion.limpiarCache();
        ServicioConversion caido = new ServicioConversion(new FrankfurterClient("http://127.0.0.1:9/"), Clock.systemUTC());
        p.comprobar("API05 sin tasa anterior: EXT-001", lanza(CodigoError.EXT_001,
                () -> caido.convertir(juan, BigDecimal.TEN, "USD", "EUR")));
        SaldosConvertidos sinTasa = caido.convertirSaldos(juan, "EUR");
        p.comprobar("INT03 los saldos se muestran igual, sin convertir y con aviso",
                sinTasa.saldos().size() == 3 && sinTasa.advertencia() != null
                && sinTasa.saldos().stream().allMatch(s -> s.saldoConvertido() == null));

        ServicioConversion.limpiarCache();
        Intermitente intermitente = new Intermitente();
        new ServicioConversion(intermitente, Clock.systemUTC()).convertir(juan, BigDecimal.TEN, "USD", "EUR");
        ServicioConversion unaHoraDespues = new ServicioConversion(intermitente,
                Clock.offset(Clock.systemUTC(), Duration.ofHours(1)));
        ResultadoConversion conAviso = unaHoraDespues.convertir(juan, new BigDecimal("100"), "USD", "EUR");
        p.comprobar("con una tasa anterior: la usa y avisa (" + conAviso.advertencia() + ")",
                conAviso.advertencia() != null && conAviso.importeConvertido().compareTo(new BigDecimal("90.00")) == 0);
        ServicioConversion.limpiarCache();
        p.terminar();
    }

    /** Responde 0.90 la primera vez y después "se cae". */
    private static final class Intermitente implements ExchangeRateProvider {

        private int llamadas;

        @Override
        public TasaCambio obtenerTasa(String origen, String destino) throws ExcepcionServicio {
            if (llamadas++ == 0) {
                return new TasaCambio(origen, destino, new BigDecimal("0.90"), LocalDate.now(), "Prueba");
            }
            throw new ExcepcionServicio(CodigoError.EXT_001);
        }
    }

    @FunctionalInterface
    interface Accion {

        void ejecutar() throws ExcepcionServicio;
    }

    static boolean lanza(CodigoError esperado, Accion accion) {
        try {
            accion.ejecutar();
            return false;
        } catch (ExcepcionServicio e) {
            return esperado.getCodigo().equals(e.getFaultInfo().codigo);
        }
    }
}
