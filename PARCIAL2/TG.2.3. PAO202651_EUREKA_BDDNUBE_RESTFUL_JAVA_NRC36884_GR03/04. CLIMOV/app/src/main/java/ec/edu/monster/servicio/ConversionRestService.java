package ec.edu.monster.servicio;

import ec.edu.monster.modelo.ConversionModelo;
import ec.edu.monster.modelo.ErrorServicioModelo;
import ec.edu.monster.modelo.SaldoConvertidoModelo;
import ec.edu.monster.modelo.SaldosConvertidosModelo;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.google.gson.JsonObject;
import static ec.edu.monster.servicio.ClienteRest.*;

/**
 * Acceso al servicio REST de conversión de monedas (ConversionWS): RF-09 y RF-10. La tasa la
 * obtiene el servidor (Frankfurter); el celular nunca llama a la API externa.
 */
public class ConversionRestService {


    private final ClienteRest cliente;

    public ConversionRestService() {
        this(new ClienteRest());
    }

    public ConversionRestService(ClienteRest cliente) {
        this.cliente = cliente;
    }

    public ConversionModelo convertir(String token, BigDecimal importe, String monedaOrigen, String monedaDestino) {
        JsonObject respuesta = cliente.solicitar("GET", "/conversion?importe=" + cod(importe) + "&origen=" + cod(monedaOrigen) + "&destino=" + cod(monedaDestino), token, null);
        JsonObject c = ClienteRest.hijo(respuesta, "conversion");
        if (c == null) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió la conversión.");
        }
        return new ConversionModelo(ClienteRest.decimal(c, "importe"), ClienteRest.texto(c, "monedaOrigen"),
                ClienteRest.texto(c, "monedaDestino"), ClienteRest.decimal(c, "tasa"),
                ClienteRest.texto(c, "fechaTasa"), ClienteRest.decimal(c, "importeConvertido"),
                ClienteRest.texto(c, "proveedor"), ClienteRest.booleano(c, "desdeCache"),
                ClienteRest.texto(c, "advertencia"));
    }

    /** RF-10 (cliente): el saldo de cada cuenta activa convertido y el total. */
    public SaldosConvertidosModelo convertirSaldos(String token, String monedaDestino) {
        JsonObject respuesta = cliente.solicitar("GET", "/conversion/saldos?destino=" + cod(monedaDestino), token, null);
        List<SaldoConvertidoModelo> saldos = new ArrayList<>();
        for (JsonObject d : ClienteRest.lista(respuesta, "saldosConvertidos")) {
            saldos.add(new SaldoConvertidoModelo(ClienteRest.texto(d, "cuenta"), ClienteRest.texto(d, "moneda"),
                    ClienteRest.decimal(d, "saldo"), ClienteRest.texto(d, "monedaDestino"),
                    ClienteRest.decimal(d, "saldoConvertido"), ClienteRest.decimal(d, "tasa")));
        }
        return new SaldosConvertidosModelo(monedaDestino, Collections.unmodifiableList(saldos),
                ClienteRest.decimal(respuesta, "totalConvertido"), ClienteRest.texto(respuesta, "advertencia"));
    }
}
