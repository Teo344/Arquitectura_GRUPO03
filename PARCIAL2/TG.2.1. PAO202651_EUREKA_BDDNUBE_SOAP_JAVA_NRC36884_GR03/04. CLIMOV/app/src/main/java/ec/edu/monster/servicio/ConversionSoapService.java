package ec.edu.monster.servicio;

import ec.edu.monster.modelo.ConversionModelo;
import ec.edu.monster.modelo.ErrorServicioModelo;
import ec.edu.monster.modelo.SaldoConvertidoModelo;
import ec.edu.monster.modelo.SaldosConvertidosModelo;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.w3c.dom.Element;

/**
 * Acceso al servicio SOAP de conversión de monedas (ConversionWS): RF-09 y RF-10. La tasa la
 * obtiene el servidor (Frankfurter); el celular nunca llama a la API externa.
 */
public class ConversionSoapService {

    private static final String SERVICIO = "ConversionWS";

    private final ClienteSoap cliente;

    public ConversionSoapService() {
        this(new ClienteSoap());
    }

    public ConversionSoapService(ClienteSoap cliente) {
        this.cliente = cliente;
    }

    public ConversionModelo convertir(String token, BigDecimal importe, String monedaOrigen, String monedaDestino) {
        Element respuesta = cliente.invocar(SERVICIO, "convertir", token,
                ClienteSoap.elemento("importe", importe.toPlainString())
                + ClienteSoap.elemento("monedaOrigen", monedaOrigen)
                + ClienteSoap.elemento("monedaDestino", monedaDestino));
        Element c = ClienteSoap.hijo(respuesta, "conversion");
        if (c == null) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió la conversión.");
        }
        return new ConversionModelo(ClienteSoap.decimal(c, "importe"), ClienteSoap.texto(c, "monedaOrigen"),
                ClienteSoap.texto(c, "monedaDestino"), ClienteSoap.decimal(c, "tasa"),
                ClienteSoap.texto(c, "fechaTasa"), ClienteSoap.decimal(c, "importeConvertido"),
                ClienteSoap.texto(c, "proveedor"), ClienteSoap.booleano(c, "desdeCache"),
                ClienteSoap.texto(c, "advertencia"));
    }

    /** RF-10 (cliente): el saldo de cada cuenta activa convertido y el total. */
    public SaldosConvertidosModelo convertirSaldos(String token, String monedaDestino) {
        Element respuesta = cliente.invocar(SERVICIO, "convertirSaldos", token,
                ClienteSoap.elemento("monedaDestino", monedaDestino));
        List<SaldoConvertidoModelo> saldos = new ArrayList<>();
        for (Element d : ClienteSoap.lista(respuesta, "saldosConvertidos", "cuentaConvertida")) {
            saldos.add(new SaldoConvertidoModelo(ClienteSoap.texto(d, "cuenta"), ClienteSoap.texto(d, "moneda"),
                    ClienteSoap.decimal(d, "saldo"), ClienteSoap.texto(d, "monedaDestino"),
                    ClienteSoap.decimal(d, "saldoConvertido"), ClienteSoap.decimal(d, "tasa")));
        }
        return new SaldosConvertidosModelo(monedaDestino, Collections.unmodifiableList(saldos),
                ClienteSoap.decimal(respuesta, "totalConvertido"), ClienteSoap.texto(respuesta, "advertencia"));
    }
}
