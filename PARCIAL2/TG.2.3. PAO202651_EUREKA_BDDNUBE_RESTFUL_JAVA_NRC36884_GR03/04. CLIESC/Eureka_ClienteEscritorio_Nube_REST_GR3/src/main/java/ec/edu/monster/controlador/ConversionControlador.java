package ec.edu.monster.controlador;

import ec.edu.monster.servicio.ClienteRESTEureka;
import ec.edu.monster.vista.ConversionVista;
import java.math.BigDecimal;
import java.util.List;

/**
 * Conversión de un importe (RF-09) y de los saldos del cliente (RF-10). La tasa la obtiene el servidor de
 * Frankfurter (caché de 30 min; si la API no responde usa la tasa anterior y avisa): el cliente nunca llama a la API.
 */
public class ConversionControlador extends ControladorBase {

    /** Monedas que publica el BCE en Frankfurter, con las del banco (USD, EUR, PEN) primero. */
    public static final List<String> MONEDAS = List.of("USD", "EUR", "PEN", "GBP", "JPY", "CAD", "MXN", "BRL",
            "CHF", "CNY", "AUD", "SEK", "NOK", "DKK", "PLN", "CZK", "HUF", "INR", "KRW", "SGD", "HKD", "NZD", "ZAR",
            "TRY", "ILS", "THB", "PHP", "MYR", "IDR", "ISK", "RON", "BGN");

    private final ConversionVista vista;
    private final ClienteRESTEureka clienteRest;

    public ConversionControlador(ConversionVista vista, ClienteRESTEureka clienteRest) {
        this.vista = vista;
        this.clienteRest = clienteRest;
    }

    public void convertir(String textoImporte, String monedaOrigen, String monedaDestino) {
        BigDecimal[] importe = new BigDecimal[1];
        if (!validar(vista, () -> {
            importe[0] = TransaccionControlador.leerImporte(textoImporte);
            TransaccionControlador.validarImporte(importe[0]);
            validarMoneda(monedaOrigen, "la moneda de origen");
            validarMoneda(monedaDestino, "la moneda de destino");
            if (monedaOrigen.equals(monedaDestino)) {
                throw new IllegalArgumentException("Elige dos monedas distintas.");
            }
        })) {
            return;
        }
        llamar(vista, () -> clienteRest.convertir(importe[0], monedaOrigen, monedaDestino), vista::mostrarConversion);
    }

    public void convertirSaldos(String monedaDestino) {
        if (validar(vista, () -> validarMoneda(monedaDestino, "la moneda de destino"))) {
            llamar(vista, () -> clienteRest.convertirSaldos(monedaDestino), vista::mostrarSaldos);
        }
    }

    private static void validarMoneda(String moneda, String nombre) {
        if (moneda == null || !moneda.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Elige " + nombre + " (código ISO de 3 letras, por ejemplo USD).");
        }
    }
}
