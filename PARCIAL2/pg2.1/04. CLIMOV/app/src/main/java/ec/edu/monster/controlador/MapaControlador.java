package ec.edu.monster.controlador;

import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.MapaRestService;
import ec.edu.monster.vista.MapaActivity;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Mashup del mapa: estadios con sus coordenadas y la mejor ruta en auto desde el punto de partida (OSRM).
 *
 * @author Antonio Revilla
 */
public class MapaControlador extends ControladorBase {

    private final MapaActivity vista;
    private final MapaRestService mapa;
    private final SesionModelo sesion;

    public MapaControlador(MapaActivity vista, MapaRestService mapa, SesionModelo sesion) {
        this.vista = vista;
        this.mapa = mapa;
        this.sesion = sesion;
    }

    public void cargar() {
        llamar(vista, () -> mapa.listarEstadiosMapa(sesion.getToken()), vista::mostrarEstadios);
    }

    public void calcularRuta(String codigoEstadio, double latitud, double longitud) {
        BigDecimal lat = BigDecimal.valueOf(latitud).setScale(6, RoundingMode.HALF_UP);
        BigDecimal lon = BigDecimal.valueOf(longitud).setScale(6, RoundingMode.HALF_UP);
        llamar(vista, () -> mapa.calcularRutaEstadio(sesion.getToken(), codigoEstadio, lat, lon), vista::mostrarRuta);
    }
}
