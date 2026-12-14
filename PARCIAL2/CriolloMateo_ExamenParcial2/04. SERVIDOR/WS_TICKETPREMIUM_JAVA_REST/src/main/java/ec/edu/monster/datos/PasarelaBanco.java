package ec.edu.monster.datos;

import ec.edu.monster.modelo.CobroQr;
import ec.edu.monster.modelo.CreditoBanco;
import ec.edu.monster.modelo.CuentaBanco;
import ec.edu.monster.modelo.EvaluacionBanco;
import ec.edu.monster.servicios.ExcepcionServicio;
import jakarta.enterprise.context.ApplicationScoped;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Los servicios del Core bancario (WS_BANCO_JAVA_REST): módulo de crédito y
 * cobros con QR. TicketPremium no ve la base bancodb.
 *
 * @author Mateo Criollo
 */
@ApplicationScoped
public class PasarelaBanco {

    /** Código del establecimiento TicketPremium en el banco (Establecimientos). */
    public static final String ESTABLECIMIENTO = "TICKETPREMIUM";

    private final ClienteRest banco = new ClienteRest("El banco", "banco");

    public EvaluacionBanco evaluar(String cedula) throws ExcepcionServicio {
        return banco.get("clientes/sujeto-credito?cedula=" + ClienteRest.codificar(cedula), EvaluacionBanco.class);
    }

    /**
     * El Core vuelve a comprobar que es sujeto de crédito y que el monto no
     * supera el máximo; si aprueba, guarda el crédito con su amortización.
     */
    public CreditoBanco otorgarCredito(String cedula, BigDecimal monto, int plazoMeses, String factura)
            throws ExcepcionServicio {
        return banco.post("creditos", Map.of("cedula", cedula, "monto", monto, "plazoMeses", plazoMeses,
                "referencia", factura), CreditoBanco.class);
    }

    public CreditoBanco credito(int codigo) throws ExcepcionServicio {
        return banco.get("creditos/" + codigo, CreditoBanco.class);
    }

    public List<CuentaBanco> cuentas(String cedula) throws ExcepcionServicio {
        return List.of(banco.get("clientes/" + ClienteRest.codificar(cedula) + "/cuentas", CuentaBanco[].class));
    }

    public CobroQr crearCobro(String factura, BigDecimal monto) throws ExcepcionServicio {
        return banco.post("cobros-qr", Map.of("establecimiento", ESTABLECIMIENTO, "referencia", factura,
                "monto", monto), CobroQr.class);
    }

    public CobroQr consultarCobro(String token) throws ExcepcionServicio {
        return banco.get("cobros-qr/" + ClienteRest.codificar(token), CobroQr.class);
    }

    /**
     * La clave de idempotencia es el número de factura: si se reintenta, el
     * banco no cobra dos veces.
     */
    public CobroQr pagarCobro(String token, String cedula, String cuenta, String factura) throws ExcepcionServicio {
        return banco.post("cobros-qr/" + ClienteRest.codificar(token) + "/pagos",
                Map.of("cedula", cedula, "cuenta", cuenta, "claveIdempotencia", factura), CobroQr.class);
    }
}
