package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.ClienteRestPrueba.get;
import static ec.edu.monster.pruebas.ClienteRestPrueba.post;
import static ec.edu.monster.pruebas.ClienteRestPrueba.put;

import ec.edu.monster.datos.ConexionBD;
import ec.edu.monster.datos.UtilSql;
import ec.edu.monster.pruebas.ClienteRestPrueba.Respuesta;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * Prueba del cobro QR: se paga una sola vez (también con pagos simultáneos), el reintento con la
 * misma clave de idempotencia devuelve el mismo pago, la cuenta debe ser del cliente, un cobro
 * vencido o anulado no se paga y los saldos cuadran. Necesita WS_BANCO_JAVA_REST desplegado.
 *
 * @author carlo
 */
public class PruebaPagoQR {

    private static final String JUAN = "1712345678";
    private static final String CUENTA_JUAN = "10000001";
    private static final String EMPRESA = "1790011223001";
    private static final String CUENTA_EMPRESA = "90000001";
    private static final int HILOS = 10;
    private static final String CORRIDA = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

    public static void main(String[] args) throws SQLException {
        System.out.println("=== PruebaPagoQR ===");
        ClienteRestPrueba prueba = new ClienteRestPrueba();

        String token = crear("A", "12.50");
        Respuesta r = post("cobros-qr", cuerpo("A", "12.50"));
        prueba.comprobar("crear el cobro con la misma referencia devuelve el mismo token", texto(r, "token").equals(token) && repetido(r));
        r = get("cobros-qr/" + token);
        prueba.comprobar("el cobro queda PENDIENTE y su contenido es la URL de la página de pago",
                texto(r, "estado").equals("PENDIENTE") && texto(r, "contenidoQr").endsWith("/PagoQR/" + token));
        r = get("cobros-qr/" + token + "/imagen");
        prueba.comprobar("la imagen del QR es un PNG", r.tipo().equals("image/png") && r.cuerpo().length > 8
                && r.cuerpo()[1] == 'P' && r.cuerpo()[2] == 'N' && r.cuerpo()[3] == 'G');

        prueba.comprobar("pagar con una cuenta que no es del cliente responde 404 CTA-001",
                pagar(token, "10000003", JUAN, "ajena").es(404, "CTA-001"));
        prueba.comprobar("pagar desde la cuenta que cobra responde 400 QR-005",
                pagar(token, CUENTA_EMPRESA, EMPRESA, "misma").es(400, "QR-005"));

        BigDecimal pagado = new BigDecimal("12.50");
        BigDecimal origen = saldo(JUAN, CUENTA_JUAN);
        BigDecimal destino = saldo(EMPRESA, CUENTA_EMPRESA);
        prueba.comprobar("el primer pago responde 200 OK-000", pagar(token, CUENTA_JUAN, JUAN, "k-" + CORRIDA).es(200, "OK-000"));
        prueba.comprobar("la cuenta de origen baja 12.50 y la de TicketPremium sube 12.50",
                iguales(saldo(JUAN, CUENTA_JUAN), origen.subtract(pagado)) && iguales(saldo(EMPRESA, CUENTA_EMPRESA), destino.add(pagado)));
        r = pagar(token, CUENTA_JUAN, JUAN, "k-" + CORRIDA);
        prueba.comprobar("el reintento con la misma clave devuelve el mismo pago (repetido)", r.http() == 200 && repetido(r));
        prueba.comprobar("un segundo pago con otra clave responde 409 QR-003",
                pagar(token, CUENTA_JUAN, JUAN, "otra-" + CORRIDA).es(409, "QR-003"));
        prueba.comprobar("el saldo solo bajó una vez", iguales(saldo(JUAN, CUENTA_JUAN), origen.subtract(pagado)));

        String vencido = crear("V", "3.00");
        try (Connection cn = ConexionBD.getInstancia().obtenerConexion()) {
            UtilSql.ejecutar(cn, "UPDATE [dbo].[CobrosQr] SET [FechaVencimiento] = DATEADD(MINUTE, -1, SYSDATETIME()) WHERE [Token] = ?", vencido);
        }
        prueba.comprobar("un cobro con la fecha de vencimiento pasada se muestra VENCIDO",
                texto(get("cobros-qr/" + vencido), "estado").equals("VENCIDO"));
        prueba.comprobar("pagar un cobro vencido responde 409 QR-002",
                pagar(vencido, CUENTA_JUAN, JUAN, "v-" + CORRIDA).es(409, "QR-002"));

        String anulado = crear("N", "3.00");
        r = put("cobros-qr/" + anulado + "/anular");
        prueba.comprobar("anular un cobro pendiente lo deja ANULADO", r.http() == 200 && texto(r, "estado").equals("ANULADO"));
        prueba.comprobar("pagar un cobro anulado responde 409 QR-003",
                pagar(anulado, CUENTA_JUAN, JUAN, "n-" + CORRIDA).es(409, "QR-003"));
        prueba.comprobar("anular un cobro pagado responde 409 QR-003", put("cobros-qr/" + token + "/anular").es(409, "QR-003"));

        String simultaneo = crear("S", "1.00");
        origen = saldo(JUAN, CUENTA_JUAN);
        List<Respuesta> pagos = IntStream.range(0, HILOS).boxed()
                .map(i -> CompletableFuture.supplyAsync(() -> pagar(simultaneo, CUENTA_JUAN, JUAN, "s" + i + "-" + CORRIDA),
                        tarea -> new Thread(tarea).start())).toList().stream().map(CompletableFuture::join).toList();
        prueba.comprobar(HILOS + " pagos simultáneos: uno OK-000 y los demás QR-003",
                pagos.stream().filter(p -> p.http() == 200).count() == 1 && pagos.stream().filter(p -> p.es(409, "QR-003")).count() == HILOS - 1);
        prueba.comprobar("el saldo baja exactamente 1.00", iguales(saldo(JUAN, CUENTA_JUAN), origen.subtract(BigDecimal.ONE)));
        prueba.comprobar("un token que no existe responde 404 QR-001", get("cobros-qr/no-existe").es(404, "QR-001"));
        prueba.terminar();
    }

    private static String cuerpo(String sufijo, String importe) {
        return "{\"cuentaDestino\":\"" + CUENTA_EMPRESA + "\",\"importe\":" + importe + ",\"concepto\":\"PruebaPagoQR\",\"referencia\":\"PRUEBA-QR-"
                + CORRIDA + "-" + sufijo + "\",\"minutosVigencia\":5}";
    }

    private static String crear(String sufijo, String importe) {
        Respuesta r = post("cobros-qr", cuerpo(sufijo, importe));
        if (r.http() != 200) {
            throw new IllegalStateException("No se pudo crear el cobro: " + r.json());
        }
        return texto(r, "token");
    }

    private static Respuesta pagar(String token, String cuenta, String cedula, String idempotencia) {
        return post("cobros-qr/" + token + "/pagar", "{\"cuentaOrigen\":\"" + cuenta + "\",\"cedula\":\"" + cedula
                + "\",\"claveIdempotencia\":\"" + idempotencia + "\"}");
    }

    private static BigDecimal saldo(String cedula, String cuenta) {
        return StreamSupport.stream(get("clientes/" + cedula + "/cuentas").lista().spliterator(), false).map(c -> c.getAsJsonObject())
                .filter(c -> c.get("numero").getAsString().equals(cuenta)).findFirst().orElseThrow().get("saldo").getAsBigDecimal();
    }

    private static String texto(Respuesta r, String campo) {
        return r.datos().get(campo).getAsString();
    }

    private static boolean repetido(Respuesta r) {
        return r.datos().get("repetido").getAsBoolean();
    }

    private static boolean iguales(BigDecimal a, BigDecimal b) {
        return a.compareTo(b) == 0;
    }
}
