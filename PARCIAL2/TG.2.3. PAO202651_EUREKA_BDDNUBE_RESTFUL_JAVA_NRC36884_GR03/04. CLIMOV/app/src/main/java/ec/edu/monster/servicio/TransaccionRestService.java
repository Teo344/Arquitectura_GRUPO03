package ec.edu.monster.servicio;

import ec.edu.monster.modelo.ResultadoTransaccionModelo;
import java.math.BigDecimal;
import com.google.gson.JsonObject;
import static ec.edu.monster.servicio.ClienteRest.*;

/**
 * Acceso al servicio REST protegido de transacciones (TransaccionWS): RF-05
 * a RF-07. El empleado del movimiento lo toma el servidor del token, nunca
 * de un parámetro (RN-06).
 */
public class TransaccionRestService {


    private final ClienteRest cliente;

    public TransaccionRestService() {
        this(new ClienteRest());
    }

    public TransaccionRestService(ClienteRest cliente) {
        this.cliente = cliente;
    }

    public ResultadoTransaccionModelo depositar(String token, String cuenta, BigDecimal importe) {
        return aResultado(cliente.solicitar("POST", "/transacciones/depositos", token, json("cuenta", cuenta, "importe", importe)));
    }

    public ResultadoTransaccionModelo retirar(String token, String cuenta, BigDecimal importe) {
        return aResultado(cliente.solicitar("POST", "/transacciones/retiros", token, json("cuenta", cuenta, "importe", importe)));
    }

    public ResultadoTransaccionModelo transferir(String token, String cuentaOrigen, String cuentaDestino,
            BigDecimal importe) {
        return aResultado(cliente.solicitar("POST", "/transacciones/transferencias", token, json("cuentaOrigen", cuentaOrigen, "cuentaDestino", cuentaDestino, "importe", importe)));
    }

    private static ResultadoTransaccionModelo aResultado(JsonObject respuesta) {
        return new ResultadoTransaccionModelo(ClienteRest.texto(respuesta, "mensaje"),
                ClienteRest.decimal(respuesta, "nuevoSaldo"), ClienteRest.entero(respuesta, "numeroMovimiento"),
                ClienteRest.entero(respuesta, "numeroMovimientoDestino"));
    }
}
