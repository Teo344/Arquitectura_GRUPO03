package ec.edu.monster.controlador;

import ec.edu.monster.servicio.ClienteWSEureka;
import ec.edu.monster.vista.MenuVista;

/** Controlador del menú: cierra la sesión (RF-02) aunque el servidor no responda o el token ya haya caducado. */
public class MenuControlador extends ControladorBase {

    private final MenuVista vista;
    private final ClienteWSEureka clienteWs;

    public MenuControlador(MenuVista vista, ClienteWSEureka clienteWs) {
        this.vista = vista;
        this.clienteWs = clienteWs;
    }

    public void cerrarSesion() {
        vista.setProcesando(true);
        enSegundoPlano(() -> {
            invalidarToken();
            enPantalla(() -> vista.volverAlLogin("Sesión cerrada correctamente.", false));
        });
    }

    /** Al cerrar la ventana con la sesión abierta también se invalida el token. */
    public void salir() {
        vista.setProcesando(true);
        enSegundoPlano(() -> {
            invalidarToken();
            enPantalla(vista::cerrarAplicacion);
        });
    }

    private void invalidarToken() {
        try {
            clienteWs.cerrarSesion();
        } catch (RuntimeException ignorada) {
            // La sesión local se descarta de todas formas (RF-02)
        }
    }
}
