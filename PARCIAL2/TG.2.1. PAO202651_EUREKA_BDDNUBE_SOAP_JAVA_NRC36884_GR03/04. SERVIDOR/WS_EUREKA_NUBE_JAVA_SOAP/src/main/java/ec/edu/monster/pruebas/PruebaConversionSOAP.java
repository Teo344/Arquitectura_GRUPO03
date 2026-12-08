package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.ClienteSoapPrueba.CLAVE;
import static ec.edu.monster.pruebas.ClienteSoapPrueba.contar;
import static ec.edu.monster.pruebas.ClienteSoapPrueba.enviar;
import static ec.edu.monster.pruebas.ClienteSoapPrueba.token;
import static ec.edu.monster.pruebas.ClienteSoapPrueba.valor;

import ec.edu.monster.integracion.ExchangeRateProvider;
import ec.edu.monster.integracion.FrankfurterClient;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Rol;
import ec.edu.monster.modelo.TasaCambio;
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
 * RF-09 y RF-10 (casos API01-06 e INT01-04 del taller): primero por SOAP contra el servidor
 * desplegado y la API real de Frankfurter (necesita internet); después el servicio directo con un
 * proveedor caído, para comprobar EXT-001 y el uso de la tasa anterior con aviso.
 *
 * @author carlo
 */
public class PruebaConversionSOAP {

    public static void main(String[] args) throws Exception {
        System.out.println("=== PruebaConversionSOAP ===");
        ClienteSoapPrueba p = new ClienteSoapPrueba();
        String cliente = token("CLIENTE", "juan", CLAVE);
        String cajero = token("CAJERO", "MONSTER", CLAVE);

        System.out.println("-- Por SOAP (API real) --");
        String usdEur = enviar("ConversionWS", cajero,
                "<ws:convertir><importe>100</importe><monedaOrigen>USD</monedaOrigen><monedaDestino>EUR</monedaDestino></ws:convertir>");
        p.esperar("API01/API03 cajero: 100 USD -> EUR", "OK-000", usdEur);
        p.comprobar("trae la tasa, su fecha (INT04) y el importe convertido",
                valor(usdEur, "tasa") != null && valor(usdEur, "fechaTasa") != null && valor(usdEur, "importeConvertido") != null);
        p.esperar("API02 cliente: EUR -> USD", "OK-000", enviar("ConversionWS", cliente,
                "<ws:convertir><importe>50</importe><monedaOrigen>EUR</monedaOrigen><monedaDestino>USD</monedaDestino></ws:convertir>"));
        p.esperar("USD -> PEN (soles de EurekaBank)", "OK-000", enviar("ConversionWS", cliente,
                "<ws:convertir><importe>100</importe><monedaOrigen>usd</monedaOrigen><monedaDestino>pen</monedaDestino></ws:convertir>"));
        p.esperar("API04 moneda no admitida XYZ", "CNV-001", enviar("ConversionWS", cliente,
                "<ws:convertir><importe>100</importe><monedaOrigen>USD</monedaOrigen><monedaDestino>XYZ</monedaDestino></ws:convertir>"));
        p.esperar("moneda mal escrita (DOLAR)", "CNV-001", enviar("ConversionWS", cliente,
                "<ws:convertir><importe>100</importe><monedaOrigen>DOLAR</monedaOrigen><monedaDestino>EUR</monedaDestino></ws:convertir>"));
        String iguales = enviar("ConversionWS", cliente,
                "<ws:convertir><importe>250</importe><monedaOrigen>USD</monedaOrigen><monedaDestino>USD</monedaDestino></ws:convertir>");
        p.comprobar("API06 monedas iguales devuelve el mismo importe", "250.00".equals(valor(iguales, "importeConvertido")));
        p.esperar("importe negativo", "MOV-001", enviar("ConversionWS", cliente,
                "<ws:convertir><importe>-1</importe><monedaOrigen>USD</monedaOrigen><monedaDestino>EUR</monedaDestino></ws:convertir>"));
        String saldos = enviar("ConversionWS", cliente,
                "<ws:convertirSaldos><monedaDestino>EUR</monedaDestino></ws:convertirSaldos>");
        p.esperar("INT01/INT02 saldos de juan en EUR", "OK-000", saldos);
        p.comprobar("sus 3 cuentas activas convertidas y el total", contar(saldos, "cuentaConvertida") == 3
                && valor(saldos, "totalConvertido") != null);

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
