package ec.edu.monster.controlador;

import ec.edu.monster.modelo.ErrorServicioModelo;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.SwingUtilities;

/**
 * Comportamiento común de los controladores: las llamadas HTTP se ejecutan
 * fuera del hilo de eventos de Swing y sus resultados vuelven a él. Si la vista
 * ya se cerró, las respuestas que lleguen después se descartan.
 */
public abstract class ControladorBase {

    private volatile boolean activo = true;

    /** La llamada HTTP no puede ejecutarse en el hilo de eventos: congelaría la ventana. */
    protected void enSegundoPlano(Runnable tarea) {
        Thread hilo = new Thread(tarea, "llamada-rest");
        hilo.setDaemon(true);
        hilo.start();
    }

    protected void enPantalla(Runnable accion) {
        SwingUtilities.invokeLater(() -> {
            if (activo) {
                accion.run();
            }
        });
    }

    /**
     * Llamada típica de EurekaBank v2: bloquea la pantalla, ejecuta la operación REST en segundo plano y entrega el
     * resultado en el hilo de Swing. Si el token caducó (AUTH-003) vuelve al login; cualquier otro error se muestra
     * en la pantalla con su código.
     */
    protected <T> void llamar(PantallaOperacion pantalla, Supplier<T> llamada, Consumer<T> alTerminar) {
        pantalla.setProcesando(true);
        enSegundoPlano(() -> {
            try {
                T resultado = llamada.get();
                enPantalla(() -> {
                    pantalla.setProcesando(false);
                    alTerminar.accept(resultado);
                });
            } catch (RuntimeException ex) {
                enPantalla(() -> {
                    pantalla.setProcesando(false);
                    if (requiereNuevoLogin(ex)) {
                        pantalla.volverAlLogin(mensajeDe(ex));
                    } else {
                        pantalla.mostrarMensaje(mensajeDe(ex), true);
                    }
                });
            }
        });
    }

    /** Valida en la pantalla: si los datos no son correctos muestra el mensaje y devuelve false. */
    protected static boolean validar(PantallaOperacion pantalla, Runnable validacion) {
        try {
            validacion.run();
            return true;
        } catch (IllegalArgumentException ex) {
            pantalla.mostrarMensaje(ex.getMessage(), true);
            return false;
        }
    }

    /** La vista se cerró: las respuestas que lleguen después se descartan. */
    public void detener() {
        activo = false;
    }

    /** AUTH-003: el token ya no es válido y hay que volver a iniciar sesión. */
    protected static boolean requiereNuevoLogin(Throwable error) {
        return error instanceof ErrorServicioModelo servicio && servicio.requiereNuevoLogin();
    }

    /** Mensaje para el empleado con el código del ERS cuando el servidor lo envía. */
    protected static String mensajeDe(Throwable error) {
        String mensaje = error == null ? null : error.getMessage();
        if (mensaje == null || mensaje.isBlank()) {
            mensaje = "No se pudo completar la operación.";
        }
        if (error instanceof ErrorServicioModelo servicio && servicio.getCodigo() != null) {
            return mensaje + " (" + servicio.getCodigo() + ")";
        }
        return mensaje;
    }
}
