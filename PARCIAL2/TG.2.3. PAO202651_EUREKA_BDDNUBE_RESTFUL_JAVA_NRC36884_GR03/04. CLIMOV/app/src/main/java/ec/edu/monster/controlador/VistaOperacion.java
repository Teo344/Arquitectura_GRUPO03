package ec.edu.monster.controlador;

/**
 * Lo que toda pantalla ofrece a su controlador: indicar que espera al servidor, mostrar un
 * mensaje y volver al login cuando el token caduca (AUTH-003). Una pantalla nueva solo implementa
 * esta interfaz para reutilizar el manejo de hilos y errores de ControladorBase.
 */
public interface VistaOperacion {

    void setProcesando(boolean procesando);

    void mostrarMensaje(String texto, boolean esError);

    void volverAlLogin(String mensaje);
}
