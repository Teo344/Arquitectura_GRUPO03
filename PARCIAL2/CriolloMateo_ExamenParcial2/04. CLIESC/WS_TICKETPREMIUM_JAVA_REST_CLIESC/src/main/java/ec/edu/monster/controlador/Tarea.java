package ec.edu.monster.controlador;

import ec.edu.monster.modelo.ErrorServicio;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Window;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/**
 * Ejecuta una llamada REST fuera del hilo de Swing y entrega el resultado en
 * él. Los errores se muestran con su código; si el token venció (AUTH-003)
 * se vuelve al login.
 *
 * @author Mateo Criollo
 */
public final class Tarea {

    private static AppControlador app;

    private Tarea() {
    }

    static void registrar(AppControlador controlador) {
        app = controlador;
    }

    public static <T> void ejecutar(Component origen, Callable<T> llamada, Consumer<T> alTerminar) {
        Window ventana = origen == null ? null : SwingUtilities.getWindowAncestor(origen);
        Component cursor = ventana != null ? ventana : origen;
        if (cursor != null) {
            cursor.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        }
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return llamada.call();
            }

            @Override
            protected void done() {
                if (cursor != null) {
                    cursor.setCursor(Cursor.getDefaultCursor());
                }
                try {
                    alTerminar.accept(get());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable causa = ex.getCause();
                    if (causa instanceof ErrorServicio e && e.requiereNuevoLogin() && app != null) {
                        app.mostrarLogin("Su sesión venció; inicie sesión otra vez.");
                        return;
                    }
                    String texto = causa instanceof ErrorServicio e ? e.mensajeCompleto() : String.valueOf(causa);
                    JOptionPane.showMessageDialog(origen, texto, "TicketPremium", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}
