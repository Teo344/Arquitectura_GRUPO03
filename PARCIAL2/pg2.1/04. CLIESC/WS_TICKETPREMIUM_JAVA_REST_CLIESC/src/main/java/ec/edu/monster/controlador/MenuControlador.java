package ec.edu.monster.controlador;

import ec.edu.monster.modelo.PartidoModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.MenuVista;
import java.util.List;

/**
 * Inicio: carga los próximos partidos y cierra la sesión aunque el servidor no responda o el token ya haya
 * caducado.
 *
 * @author Antonio Revilla
 */
public class MenuControlador extends ControladorBase {

    private static final int PROXIMOS = 3;

    private final MenuVista vista;
    private final ClienteRESTTicketPremium clienteRest;

    public MenuControlador(MenuVista vista, ClienteRESTTicketPremium clienteRest) {
        this.vista = vista;
        this.clienteRest = clienteRest;
    }

    public void cargar() {
        llamar(vista, clienteRest::listarPartidos, (List<PartidoModelo> partidos) -> vista.mostrarProximos(
                partidos.subList(0, Math.min(PROXIMOS, partidos.size())), partidos.size()));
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
            clienteRest.cerrarSesion();
        } catch (RuntimeException ignorada) {
            // La sesión local se descarta de todas formas
        }
    }
}
