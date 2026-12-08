package ec.edu.monster.controlador;

/** Lo que un controlador necesita de cualquier pantalla de operación para informar el avance y los errores. */
public interface PantallaOperacion {

    void setProcesando(boolean procesando);

    void mostrarMensaje(String texto, boolean esError);

    /** AUTH-003: el token ya no es válido. */
    void volverAlLogin(String mensaje);
}
