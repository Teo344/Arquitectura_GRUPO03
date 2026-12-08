package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.ClienteRestPrueba.CLAVE;
import static ec.edu.monster.pruebas.ClienteRestPrueba.contarFilas;
import static ec.edu.monster.pruebas.ClienteRestPrueba.cuentasDescuadradas;
import static ec.edu.monster.pruebas.ClienteRestPrueba.json;
import static ec.edu.monster.pruebas.ClienteRestPrueba.post;
import static ec.edu.monster.pruebas.ClienteRestPrueba.saldo;
import static ec.edu.monster.pruebas.ClienteRestPrueba.token;

import ec.edu.monster.pruebas.ClienteRestPrueba.Respuesta;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Concurrencia del pago con QR por REST, contra el servidor desplegado (bloqueo ordenado con FOR
 * UPDATE, pool de conexiones e idempotencia):
 * <ol>
 *   <li>10 POST /pagos distintos de 1.00 al mismo tiempo desde la misma cuenta: el saldo baja
 *       exactamente 10.00 y el comercio sube 10.00.</li>
 *   <li>5 POST /pagos simultáneos con la MISMA clave de idempotencia: un solo pago y un solo
 *       débito.</li>
 * </ol>
 *
 * @author carlo
 */
public class PruebaConcurrenciaPagoQR {

    private static final String QR = "11111111-1111-4111-8111-111111111111";
    private static final String ORIGEN = "00100002";
    private static final String COMERCIO = "00200004";

    public static void main(String[] args) throws Exception {
        System.out.println("=== PruebaConcurrenciaPagoQR ===");
        ClienteRestPrueba p = new ClienteRestPrueba();
        String alan = token("CLIENTE", "alan", CLAVE);

        BigDecimal origenAntes = saldo(ORIGEN);
        BigDecimal comercioAntes = saldo(COMERCIO);
        int correctos = 0;
        for (Respuesta r : lanzar(10, () -> pagar(alan, BigDecimal.ONE, UUID.randomUUID().toString()))) {
            if ("OK-000".equals(r.codigo()) && r.http() == 200) {
                correctos++;
            } else {
                System.out.println("  error: " + r.http() + " " + r.json());
            }
        }
        p.comprobar("los 10 pagos simultáneos terminaron con 200 OK-000 (" + correctos + ")", correctos == 10);
        p.comprobar("saldo del cliente -10.00", saldo(ORIGEN).compareTo(origenAntes.subtract(BigDecimal.TEN)) == 0);
        p.comprobar("saldo del comercio +10.00", saldo(COMERCIO).compareTo(comercioAntes.add(BigDecimal.TEN)) == 0);

        String clave = UUID.randomUUID().toString();
        BigDecimal antesMisma = saldo(ORIGEN);
        Set<String> referencias = new HashSet<>();
        for (Respuesta r : lanzar(5, () -> pagar(alan, new BigDecimal("1.50"), clave))) {
            referencias.add(r.texto("pago.referencia"));
        }
        p.comprobar("5 envíos con la misma clave: un solo comprobante " + referencias,
                referencias.size() == 1 && !referencias.contains(null));
        p.comprobar("un solo débito de 1.50", saldo(ORIGEN).compareTo(antesMisma.subtract(new BigDecimal("1.50"))) == 0);
        p.comprobar("un solo pago con esa clave",
                contarFilas("SELECT COUNT(*) FROM pagos WHERE clave_idempotencia = '" + clave + "'") == 1);
        p.comprobar("Cuadre: saldo y contador OK en todas las cuentas", cuentasDescuadradas() == 0);
        p.terminar();
    }

    private static Respuesta pagar(String token, BigDecimal importe, String clave) throws Exception {
        return post(token, "pagos", json("tokenQR", QR, "cuentaOrigen", ORIGEN, "importe", importe,
                "claveIdempotencia", clave));
    }

    @FunctionalInterface
    interface Tarea {

        Respuesta ejecutar() throws Exception;
    }

    /** Lanza las peticiones a la vez (todas esperan la misma señal) y devuelve sus respuestas. */
    private static List<Respuesta> lanzar(int cantidad, Tarea tarea) throws Exception {
        ExecutorService hilos = Executors.newFixedThreadPool(cantidad);
        CountDownLatch salida = new CountDownLatch(1);
        List<Future<Respuesta>> futuros = new ArrayList<>();
        for (int i = 0; i < cantidad; i++) {
            futuros.add(hilos.submit(() -> {
                salida.await();
                return tarea.ejecutar();
            }));
        }
        salida.countDown();
        List<Respuesta> respuestas = new ArrayList<>();
        for (Future<Respuesta> f : futuros) {
            respuestas.add(f.get());
        }
        hilos.shutdown();
        return respuestas;
    }
}
