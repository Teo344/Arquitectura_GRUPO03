package ec.edu.monster.servicios;

import jakarta.annotation.Resource;
import jakarta.enterprise.concurrent.ManagedScheduledExecutorService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Tarea de fondo: cada qr.segundos-conciliacion pone al día las facturas PENDIENTE_QR (pagadas,
 * vencidas o anuladas en el Banco) y libera los asientos de compras que se interrumpieron. Se detiene
 * al replegar la aplicación.
 *
 * @author carlo
 */
@WebListener
public class ConciliadorQr implements ServletContextListener {

    private static final Logger LOG = Logger.getLogger(ConciliadorQr.class.getName());

    @Resource
    private ManagedScheduledExecutorService planificador;

    @Inject
    private ServicioPagoQr servicio;

    @Inject
    @ConfigProperty(name = "qr.segundos-conciliacion", defaultValue = "30")
    private int segundos;

    private ScheduledFuture<?> tarea;

    @Override
    public void contextInitialized(ServletContextEvent evento) {
        int intervalo = Math.max(5, segundos);
        tarea = planificador.scheduleWithFixedDelay(this::conciliar, intervalo, intervalo, TimeUnit.SECONDS);
    }

    @Override
    public void contextDestroyed(ServletContextEvent evento) {
        if (tarea != null) {
            tarea.cancel(true);
        }
    }

    /** Una excepción cancelaría la tarea: se registra y se intenta en la siguiente vuelta. */
    private void conciliar() {
        try {
            servicio.conciliarPendientes();
        } catch (RuntimeException e) {
            LOG.log(Level.WARNING, "Conciliación de cobros QR: {0}", e.getMessage());
        }
    }
}
