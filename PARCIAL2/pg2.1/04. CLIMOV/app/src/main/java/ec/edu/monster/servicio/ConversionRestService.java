package ec.edu.monster.servicio;

import ec.edu.monster.modelo.ConversionModelo;
import ec.edu.monster.modelo.MonedaModelo;
import java.math.BigDecimal;
import java.util.List;

/**
 * Recurso /conversion: monedas y conversión de un importe (Frankfurter, desde el servidor).
 *
 * @author Antonio Revilla
 */
public class ConversionRestService implements ContratoRest {

    private final ClienteRest cliente;

    public ConversionRestService() {
        this(new ClienteRest());
    }

    public ConversionRestService(ClienteRest cliente) {
        this.cliente = cliente;
    }

    public List<MonedaModelo> listarMonedas(String token) {
        return MapeoRest.convertir(ClienteRest.leer(cliente.consultar(token, "/conversion/monedas"), DatosMonedas.class).detalle,
                m -> new MonedaModelo(m.codigo, m.nombre, m.simbolo));
    }

    public ConversionModelo convertirMoneda(String token, BigDecimal importe, String monedaOrigen, String monedaDestino) {
        DatosConversion c = ClienteRest.leer(cliente.consultar(token, "/conversion?importe=" + ClienteRest.cod(importe == null ? "" : importe.toPlainString())
                + "&origen=" + ClienteRest.cod(monedaOrigen) + "&destino=" + ClienteRest.cod(monedaDestino)), DatosConversion.class);
        return new ConversionModelo(c.importe, c.origen, c.destino, c.tasa, c.fecha, c.convertido, c.proveedor, c.aviso);
    }
}
