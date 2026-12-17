package ec.edu.monster.controladores.recursos;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.annotation.Resource;
import jakarta.enterprise.concurrent.ManagedThreadFactory;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;

/**
 * Hilos propios para las peticiones que esperan a la Federación o al Banco. Los tres servidores pueden
 * estar en el mismo Payara, cuyo pool HTTP tiene 5 hilos por defecto: si cinco compras simultáneas
 * esperaran en esos hilos, no quedaría ninguno para que los otros dos servidores les respondan.
 *
 * @author carlo
 */
@ApplicationScoped
public class EjecutorPeticiones {

    @Resource
    private ManagedThreadFactory fabrica;

    private ExecutorService hilos;

    @PostConstruct
    void iniciar() {
        hilos = Executors.newCachedThreadPool(fabrica);
    }

    @PreDestroy
    void detener() {
        hilos.shutdownNow();
    }

    public <T> CompletionStage<T> ejecutar(Supplier<T> trabajo) {
        return CompletableFuture.supplyAsync(trabajo, hilos);
    }
}
