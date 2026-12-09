package ec.edu.monster.controlador;

import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.AutenticacionRestService;
import ec.edu.monster.vista.MenuActivity;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador del menú principal: entrega las opciones del rol de la sesión, abre cada una y
 * cierra la sesión (RF-02).
 */
public class MenuControlador extends ControladorBase {

    private final MenuActivity vista;
    private final AutenticacionRestService autenticacion;
    private final SesionModelo sesion;

    public MenuControlador(MenuActivity vista, AutenticacionRestService autenticacion, SesionModelo sesion) {
        this.vista = vista;
        this.autenticacion = autenticacion;
        this.sesion = sesion;
    }

    /** Opciones que puede usar el rol de la sesión, en el orden del menú. */
    public List<OpcionMenu> opciones() {
        List<OpcionMenu> lista = new ArrayList<>();
        for (OpcionMenu opcion : OpcionMenu.values()) {
            if (opcion.disponiblePara(sesion.isCajero())) {
                lista.add(opcion);
            }
        }
        return lista;
    }

    public void abrir(OpcionMenu opcion) {
        if (opcion.disponiblePara(sesion.isCajero())) {
            vista.mostrarOpcion(opcion);
        } else {
            vista.mostrarMensaje("Tu tipo de usuario no tiene acceso a esa opción.", true);
        }
    }

    /**
     * Invalida el token en el servidor. Aunque el servidor no responda o el token ya haya
     * caducado, la sesión local termina y se vuelve al login.
     */
    public void cerrarSesion() {
        vista.setProcesando(true);
        enSegundoPlano(() -> {
            try {
                autenticacion.cerrarSesion(sesion.getToken());
            } catch (RuntimeException ignorada) {
                // La sesión local se descarta de todas formas (RF-02)
            }
            enPantalla(() -> vista.volverAlLogin("Sesión cerrada correctamente.", false));
        });
    }
}
