package ec.edu.monster.controlador;

import android.os.Handler;
import android.os.Looper;
import ec.edu.monster.modelo.ErrorServicioModelo;

/**
 * Comportamiento común de los controladores: las llamadas REST se ejecutan fuera del hilo de la
 * interfaz y sus resultados vuelven a él. Si la vista ya se cerró, las respuestas que lleguen
 * después se descartan. llamar() reúne el patrón de todas las pantallas: mostrar la espera,
 * llamar al servidor y entregar el resultado o el error con su código.
 */
public abstract class ControladorBase {

    /** Llamada al servidor que devuelve un resultado (se ejecuta en segundo plano). */
    public interface Llamada<T> {
        T ejecutar();
    }

    /** Qué hacer en pantalla con el resultado o con el error. */
    public interface Accion<T> {
        void aplicar(T valor);
    }

    private final Handler hiloPrincipal = new Handler(Looper.getMainLooper());
    private volatile boolean activo = true;

    /** La llamada REST no puede ejecutarse en el hilo de la interfaz. */
    protected void enSegundoPlano(Runnable tarea) {
        new Thread(tarea).start();
    }

    protected void enPantalla(Runnable accion) {
        hiloPrincipal.post(() -> {
            if (activo) {
                accion.run();
            }
        });
    }

    /** Llama al servidor y entrega el resultado; un error se muestra en la vista con su código. */
    protected <T> void llamar(VistaOperacion vista, Llamada<T> llamada, Accion<T> alTerminar) {
        llamar(vista, llamada, alTerminar, error -> vista.mostrarMensaje(mensajeDe(error), true));
    }

    /** Igual que el anterior, pero el controlador decide qué hacer con el error (salvo AUTH-003). */
    protected <T> void llamar(VistaOperacion vista, Llamada<T> llamada, Accion<T> alTerminar,
            Accion<RuntimeException> alFallar) {
        vista.setProcesando(true);
        enSegundoPlano(() -> {
            try {
                T resultado = llamada.ejecutar();
                enPantalla(() -> {
                    vista.setProcesando(false);
                    alTerminar.aplicar(resultado);
                });
            } catch (RuntimeException ex) {
                enPantalla(() -> {
                    vista.setProcesando(false);
                    if (requiereNuevoLogin(ex)) {
                        vista.volverAlLogin(mensajeDe(ex));
                    } else {
                        alFallar.aplicar(ex);
                    }
                });
            }
        });
    }

    /** La vista se cerró: las respuestas que lleguen después se descartan. */
    public void detener() {
        activo = false;
        hiloPrincipal.removeCallbacksAndMessages(null);
    }

    /** AUTH-003: el token ya no es válido y hay que volver a iniciar sesión. */
    protected static boolean requiereNuevoLogin(Throwable error) {
        return error instanceof ErrorServicioModelo && ((ErrorServicioModelo) error).requiereNuevoLogin();
    }

    /** Error enviado por el servidor (con código), no una falla de comunicación. */
    protected static boolean esErrorDelServidor(Throwable error) {
        return error instanceof ErrorServicioModelo && ((ErrorServicioModelo) error).getCodigo() != null;
    }

    /** Mensaje para el usuario con el código de error cuando el servidor lo envía. */
    protected static String mensajeDe(Throwable error) {
        String mensaje = error == null ? null : error.getMessage();
        if (mensaje == null || mensaje.trim().isEmpty()) {
            mensaje = "No se pudo completar la operación.";
        }
        if (error instanceof ErrorServicioModelo && ((ErrorServicioModelo) error).getCodigo() != null) {
            return mensaje + " (" + ((ErrorServicioModelo) error).getCodigo() + ")";
        }
        return mensaje;
    }
}
