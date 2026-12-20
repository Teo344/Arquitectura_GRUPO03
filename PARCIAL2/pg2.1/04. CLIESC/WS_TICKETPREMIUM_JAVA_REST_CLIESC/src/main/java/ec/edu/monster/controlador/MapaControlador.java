package ec.edu.monster.controlador;

import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.MapaVista;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Mashup del mapa: estadios con sus coordenadas y la mejor ruta en auto desde el punto de partida (OSRM).
 *
 * @author Antonio Revilla
 */
public class MapaControlador extends ControladorBase {

    private final MapaVista vista;
    private final ClienteRESTTicketPremium clienteRest;

    public MapaControlador(MapaVista vista, ClienteRESTTicketPremium clienteRest) {
        this.vista = vista;
        this.clienteRest = clienteRest;
    }

    public void cargar() {
        llamar(vista, clienteRest::listarEstadiosMapa, vista::mostrarEstadios);
    }

    public void calcularRuta(String codigoEstadio, double latitud, double longitud) {
        BigDecimal lat = BigDecimal.valueOf(latitud).setScale(6, RoundingMode.HALF_UP);
        BigDecimal lon = BigDecimal.valueOf(longitud).setScale(6, RoundingMode.HALF_UP);
        llamar(vista, () -> clienteRest.calcularRutaEstadio(codigoEstadio, lat, lon), vista::mostrarRuta);
    }
}
