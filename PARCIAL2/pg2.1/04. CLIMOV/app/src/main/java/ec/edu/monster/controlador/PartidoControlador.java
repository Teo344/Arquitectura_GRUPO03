package ec.edu.monster.controlador;

import ec.edu.monster.modelo.PartidoModelo;
import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.PartidoRestService;
import ec.edu.monster.vista.PartidosActivity;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Funcionalidad 1: partidos disponibles agrupados por día.
 *
 * @author Antonio Revilla
 */
public class PartidoControlador extends ControladorBase {

    private final PartidosActivity vista;
    private final PartidoRestService partidos;
    private final SesionModelo sesion;

    public PartidoControlador(PartidosActivity vista, PartidoRestService partidos, SesionModelo sesion) {
        this.vista = vista;
        this.partidos = partidos;
        this.sesion = sesion;
    }

    public void cargar() {
        llamar(vista, () -> partidos.listarPartidos(sesion.getToken()), lista -> {
            Map<String, List<PartidoModelo>> porDia = new LinkedHashMap<>();
            for (PartidoModelo p : lista) {
                porDia.computeIfAbsent(p.getDia(), d -> new java.util.ArrayList<>()).add(p);
            }
            vista.mostrarPartidos(porDia);
        });
    }
}
