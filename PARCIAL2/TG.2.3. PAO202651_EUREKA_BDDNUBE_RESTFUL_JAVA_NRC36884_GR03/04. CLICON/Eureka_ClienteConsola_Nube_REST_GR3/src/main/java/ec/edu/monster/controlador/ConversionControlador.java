package ec.edu.monster.controlador;

import ec.edu.monster.modelo.ConversionModelo;
import ec.edu.monster.modelo.SaldosConvertidosModelo;
import ec.edu.monster.servicio.ClienteRESTEureka;
import java.math.BigDecimal;
import java.util.Locale;

/** Conversión de monedas (RF-09) y saldos convertidos (RF-10). La tasa la obtiene el servidor. */
public class ConversionControlador {

    private final ClienteRESTEureka clienteWs;

    public ConversionControlador(ClienteRESTEureka clienteWs) {
        this.clienteWs = clienteWs;
    }

    public ConversionModelo convertir(BigDecimal importe, String monedaOrigen, String monedaDestino) {
        if (importe == null || importe.signum() < 0) {
            throw new IllegalArgumentException("El importe no puede ser negativo.");
        }
        return clienteWs.convertir(importe, moneda(monedaOrigen), moneda(monedaDestino));
    }

    public SaldosConvertidosModelo convertirSaldos(String monedaDestino) {
        return clienteWs.convertirSaldos(moneda(monedaDestino));
    }

    /** Código ISO de 3 letras en mayúsculas (USD, PEN, EUR...). */
    static String moneda(String texto) {
        String codigo = texto == null ? "" : texto.trim().toUpperCase(Locale.ROOT);
        if (!codigo.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("La moneda debe ser un código de 3 letras, por ejemplo USD, PEN o EUR.");
        }
        return codigo;
    }
}
