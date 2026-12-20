package ec.edu.monster.controlador;

import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.AutenticacionRestService;
import ec.edu.monster.servicio.PartidoRestService;
import ec.edu.monster.vista.MenuActivity;

/**
 * Pantalla de inicio: próximos partidos y cierre de sesión.
 *
 * @author Antonio Revilla
 */
public class MenuControlador extends ControladorBase {

    private static final int PROXIMOS = 3;

    private final MenuActivity vista;
    private final AutenticacionRestService autenticacion;
    private final PartidoRestService partidos;
    private final SesionModelo sesion;

    public MenuControlador(MenuActivity vista, AutenticacionRestService autenticacion, PartidoRestService partidos,
            SesionModelo sesion) {
        this.vista = vista;
        this.autenticacion = autenticacion;
        this.partidos = partidos;
        this.sesion = sesion;
    }

    public void cargar() {
        llamar(vista, () -> partidos.listarPartidos(sesion.getToken()),
                lista -> vista.mostrarProximos(lista.subList(0, Math.min(PROXIMOS, lista.size())), lista.size()));
    }

    /** Invalida el token en el servidor; la app vuelve al login aunque el servidor no responda. */
    public void cerrarSesion() {
        llamar(vista, () -> {
            autenticacion.cerrarSesion(sesion.getToken());
            return true;
        }, ok -> vista.volverAlLogin("Sesión cerrada.", false), error -> vista.volverAlLogin("Sesión cerrada.", false));
    }
}
