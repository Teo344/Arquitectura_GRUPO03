package ec.edu.monster.pruebas;

import ec.edu.monster.model.Cuenta;
import ec.edu.monster.service.CuentaService;
import ec.edu.monster.service.ResultadoTransaccion;
import ec.edu.monster.service.TransaccionService;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Evidencia del bloqueo pesimista (PESSIMISTIC_WRITE): {@value #HILOS} hilos retiran 1.00 de la
 * misma cuenta exactamente al mismo tiempo. Sin bloqueo, dos hilos leerían el mismo saldo y el
 * mismo contador (saldo perdido o número de movimiento repetido). Con bloqueo, las operaciones
 * se ordenan: el saldo baja exactamente {@value #HILOS}.00 y los números son consecutivos.
 */
public final class PruebaConcurrenciaNucleo {

    private static final String CLIENTE = "00005";
    private static final String CUENTA = "00100002";
    private static final int HILOS = 10;

    private PruebaConcurrenciaNucleo() {
    }

    public static void main(String[] args) throws Exception {
        Comprobador c = new Comprobador();
        CuentaService cuentas = new CuentaService();
        TransaccionService transacciones = new TransaccionService();

        Cuenta antes = cuentas.cuentaDelCliente(CLIENTE, CUENTA);
        System.out.println("Saldo inicial " + antes.getSaldo() + ", contador " + antes.getContadorMovimientos());

        ExecutorService hilos = Executors.newFixedThreadPool(HILOS);
        CountDownLatch salida = new CountDownLatch(1);
        List<Future<ResultadoTransaccion>> resultados = new ArrayList<>();
        for (int i = 0; i < HILOS; i++) {
            resultados.add(hilos.submit(() -> {
                salida.await();
                return transacciones.retirar(CLIENTE, CUENTA, BigDecimal.ONE);
            }));
        }
        salida.countDown();
        Set<Integer> numeros = new TreeSet<>();
        int correctos = 0;
        for (Future<ResultadoTransaccion> resultado : resultados) {
            try {
                numeros.add(resultado.get().numeroMovimiento());
                correctos++;
            } catch (Exception e) {
                System.out.println("  hilo con error: " + e.getCause());
            }
        }
        hilos.shutdown();

        Cuenta despues = cuentas.cuentaDelCliente(CLIENTE, CUENTA);
        c.comprobar("Los " + HILOS + " retiros terminaron bien", correctos == HILOS);
        c.comprobar("Saldo final = inicial - " + HILOS + " (" + despues.getSaldo() + ")",
                despues.getSaldo().compareTo(antes.getSaldo().subtract(BigDecimal.valueOf(HILOS))) == 0);
        c.comprobar("Contador final = inicial + " + HILOS + " (" + despues.getContadorMovimientos() + ")",
                despues.getContadorMovimientos() == antes.getContadorMovimientos() + HILOS);
        c.comprobar("Números de movimiento distintos y consecutivos " + numeros,
                numeros.size() == HILOS && numeros.iterator().next() == antes.getContadorMovimientos() + 1);
        c.comprobar("Todas las cuentas cuadran", Comprobador.cuentasDescuadradas().isEmpty());
        c.terminar();
    }
}
