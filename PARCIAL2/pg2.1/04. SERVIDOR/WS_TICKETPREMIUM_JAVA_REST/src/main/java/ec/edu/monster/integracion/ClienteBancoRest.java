package ec.edu.monster.integracion;

import com.google.gson.reflect.TypeToken;
import ec.edu.monster.modelo.CodigoError;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * El core bancario (WS_BANCO_JAVA_REST): crédito directo, cuentas y cobros QR.
 *
 * @author carlo
 */
@ApplicationScoped
public class ClienteBancoRest extends ClienteRest {

    private static final Type CUENTAS = new TypeToken<List<DatosBanco.Cuenta>>() { }.getType();
    private static final Type CREDITOS = new TypeToken<List<DatosBanco.Credito>>() { }.getType();

    @Inject
    @ConfigProperty(name = "integracion.url-banco")
    String url;

    public ClienteBancoRest() {
        super("Banco", "banco.clave-api", CodigoError.INT_002);
    }

    @Override
    protected String url() {
        return url;
    }

    public DatosBanco.Evaluacion sujetoCredito(String cedula) {
        return get("clientes/" + cedula + "/sujeto-credito", DatosBanco.Evaluacion.class);
    }

    public List<DatosBanco.Cuenta> cuentas(String cedula) {
        return get("clientes/" + cedula + "/cuentas", CUENTAS);
    }

    public DatosBanco.Credito simular(BigDecimal monto, int plazo) {
        return get("creditos/simulacion?monto=" + monto.toPlainString() + "&plazo=" + plazo, DatosBanco.Credito.class);
    }

    public DatosBanco.Credito crearCredito(String cedula, BigDecimal monto, int plazoMeses, String referencia) {
        return post("creditos", Map.of("cedula", cedula, "monto", monto, "plazoMeses", plazoMeses, "referencia", referencia),
                DatosBanco.Credito.class);
    }

    public DatosBanco.Credito credito(int codigo) {
        return get("creditos/" + codigo, DatosBanco.Credito.class);
    }

    public List<DatosBanco.Credito> creditos(String cedula) {
        return get("creditos?cedula=" + cedula, CREDITOS);
    }

    public DatosBanco.Credito pagarCuota(int codigo, int numero, String cedula, String cuentaOrigen) {
        return post("creditos/" + codigo + "/cuotas/" + numero + "/pagar", Map.of("cedula", cedula, "cuentaOrigen", cuentaOrigen),
                DatosBanco.Credito.class);
    }

    /** Anula el crédito de una factura que no se completó; si el Banco no llegó a crearlo no hace nada. */
    public void anularCreditoDe(String referencia) {
        ejecutar("PUT", "creditos/referencia/" + referencia + "/anular", null);
    }

    public DatosBanco.Cobro crearCobro(String cuentaDestino, BigDecimal importe, String concepto, String referencia, int minutosVigencia) {
        return post("cobros-qr", Map.of("cuentaDestino", cuentaDestino, "importe", importe, "concepto", concepto,
                "referencia", referencia, "minutosVigencia", minutosVigencia), DatosBanco.Cobro.class);
    }

    public DatosBanco.Cobro cobro(String token) {
        return get("cobros-qr/" + token, DatosBanco.Cobro.class);
    }

    public byte[] imagenCobro(String token) {
        return bytes("cobros-qr/" + token + "/imagen");
    }

    public DatosBanco.Pago pagarCobro(String token, String cuentaOrigen, String cedula, String claveIdempotencia) {
        return post("cobros-qr/" + token + "/pagar", Map.of("cuentaOrigen", cuentaOrigen, "cedula", cedula,
                "claveIdempotencia", claveIdempotencia), DatosBanco.Pago.class);
    }

    public DatosBanco.Pago pagoDeCobro(String token) {
        return get("cobros-qr/" + token + "/pago", DatosBanco.Pago.class);
    }

    public void anularCobro(String token) {
        ejecutar("PUT", "cobros-qr/" + token + "/anular", null);
    }
}
