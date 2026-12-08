package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.ClienteSoapPrueba.contarFilas;
import static ec.edu.monster.pruebas.ClienteSoapPrueba.cuentasDescuadradas;
import static ec.edu.monster.pruebas.ClienteSoapPrueba.saldo;

import ec.edu.monster.modelo.Pago;
import ec.edu.monster.modelo.Rol;
import ec.edu.monster.seguridad.Sesion;
import ec.edu.monster.servicios.ServicioPagoQR;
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
 * Concurrencia del pago con QR (bloqueo ordenado con FOR UPDATE e idempotencia), con el servicio
 * directo contra la BD de db.properties:
 * <ol>
 *   <li>10 pagos distintos de 1.00 al mismo tiempo desde la misma cuenta: el saldo baja exactamente
 *       10.00 y el comercio sube 10.00.</li>
 *   <li>5 envíos simultáneos con la MISMA clave de idempotencia: un solo pago y un solo débito.</li>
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
        ClienteSoapPrueba p = new ClienteSoapPrueba();
        Sesion alan = new Sesion("9999", "alan", "ALAN", null, null, 0, Rol.CLIENTE, "00005");
        ServicioPagoQR servicio = new ServicioPagoQR();

        BigDecimal origenAntes = saldo(ORIGEN);
        BigDecimal comercioAntes = saldo(COMERCIO);
        List<Future<Pago>> distintos = lanzar(10, i -> servicio.pagarQR(alan, QR, ORIGEN, BigDecimal.ONE,
                UUID.randomUUID().toString()));
        int correctos = 0;
        for (Future<Pago> f : distintos) {
            try {
                f.get();
                correctos++;
            } catch (Exception e) {
                System.out.println("  error: " + e.getCause());
            }
        }
        p.comprobar("los 10 pagos simultáneos terminaron bien", correctos == 10);
        p.comprobar("saldo del cliente -10.00", saldo(ORIGEN).compareTo(origenAntes.subtract(BigDecimal.TEN)) == 0);
        p.comprobar("saldo del comercio +10.00", saldo(COMERCIO).compareTo(comercioAntes.add(BigDecimal.TEN)) == 0);

        String clave = UUID.randomUUID().toString();
        BigDecimal antesMisma = saldo(ORIGEN);
        List<Future<Pago>> mismos = lanzar(5, i -> servicio.pagarQR(alan, QR, ORIGEN, new BigDecimal("1.50"), clave));
        Set<String> referencias = new HashSet<>();
        for (Future<Pago> f : mismos) {
            try {
                referencias.add(f.get().referencia());
            } catch (Exception e) {
                System.out.println("  error: " + e.getCause());
            }
        }
        p.comprobar("5 envíos con la misma clave: un solo comprobante " + referencias, referencias.size() == 1);
        p.comprobar("un solo débito de 1.50", saldo(ORIGEN).compareTo(antesMisma.subtract(new BigDecimal("1.50"))) == 0);
        p.comprobar("un solo pago con esa clave",
                contarFilas("SELECT COUNT(*) FROM pagos WHERE clave_idempotencia = '" + clave + "'") == 1);
        p.comprobar("Cuadre: saldo y contador OK en todas las cuentas", cuentasDescuadradas() == 0);
        p.terminar();
    }

    @FunctionalInterface
    interface Tarea {

        Pago ejecutar(int indice) throws Exception;
    }

    private static List<Future<Pago>> lanzar(int cantidad, Tarea tarea) throws InterruptedException {
        ExecutorService hilos = Executors.newFixedThreadPool(cantidad);
        CountDownLatch salida = new CountDownLatch(1);
        List<Future<Pago>> futuros = new ArrayList<>();
        for (int i = 0; i < cantidad; i++) {
            int indice = i;
            futuros.add(hilos.submit(() -> {
                salida.await();
                return tarea.ejecutar(indice);
            }));
        }
        salida.countDown();
        hilos.shutdown();
        return futuros;
    }
}
