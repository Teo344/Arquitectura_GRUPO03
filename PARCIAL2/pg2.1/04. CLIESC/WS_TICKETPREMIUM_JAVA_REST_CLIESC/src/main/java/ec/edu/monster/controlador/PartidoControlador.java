package ec.edu.monster.controlador;

import ec.edu.monster.modelo.PartidoModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.PartidosVista;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Selección de Partidos: los partidos disponibles que el servidor obtiene de la FIFA, agrupados por día.
 *
 * @author Antonio Revilla
 */
public class PartidoControlador extends ControladorBase {

    private final PartidosVista vista;
    private final ClienteRESTTicketPremium clienteRest;

    public PartidoControlador(PartidosVista vista, ClienteRESTTicketPremium clienteRest) {
        this.vista = vista;
        this.clienteRest = clienteRest;
    }

    public void cargar() {
        llamar(vista, clienteRest::listarPartidos, partidos -> {
            Map<String, List<PartidoModelo>> porDia = new LinkedHashMap<>();
            for (PartidoModelo partido : partidos) {
                porDia.computeIfAbsent(partido.getDia(), d -> new ArrayList<>()).add(partido);
            }
            vista.mostrarPartidos(porDia, partidos.size());
        });
    }
}
