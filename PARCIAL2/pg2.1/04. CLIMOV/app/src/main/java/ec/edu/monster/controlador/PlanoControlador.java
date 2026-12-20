package ec.edu.monster.controlador;

import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.AdministracionRestService;
import ec.edu.monster.servicio.PartidoRestService;
import ec.edu.monster.vista.PlanoAdminActivity;

/**
 * Plano detallado de un partido (solo ADMIN): quién compró cada asiento y quién se sienta.
 *
 * @author Antonio Revilla
 */
public class PlanoControlador extends ControladorBase {

    private final PlanoAdminActivity vista;
    private final AdministracionRestService administracion;
    private final PartidoRestService partidos;
    private final SesionModelo sesion;

    public PlanoControlador(PlanoAdminActivity vista, AdministracionRestService administracion,
            PartidoRestService partidos, SesionModelo sesion) {
        this.vista = vista;
        this.administracion = administracion;
        this.partidos = partidos;
        this.sesion = sesion;
    }

    public void cargarPartidos() {
        llamar(vista, () -> administracion.listarPartidosCatalogo(sesion.getToken()), vista::mostrarPartidos);
    }

    public void plano(String codigoPartido) {
        llamar(vista, () -> partidos.consultarPlano(sesion.getToken(), codigoPartido),
                vista::mostrarPlano);
    }
}
