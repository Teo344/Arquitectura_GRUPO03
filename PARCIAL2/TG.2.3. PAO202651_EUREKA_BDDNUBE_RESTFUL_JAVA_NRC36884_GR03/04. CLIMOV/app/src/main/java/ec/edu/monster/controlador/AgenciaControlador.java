package ec.edu.monster.controlador;

import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.AgenciaRestService;
import ec.edu.monster.vista.AgenciaActivity;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Agencias activas (RF-11) y ruta hasta una agencia (RF-12), para los dos roles. La ruta la
 * calcula el servidor con OSRM; el celular solo dibuja la línea que devuelve. El origen sale del
 * GPS, de un toque en el mapa, de un punto conocido de Quito o se escribe a mano.
 */
public class AgenciaControlador extends ControladorBase {

    /** Puntos conocidos de Quito (los mismos de la consola y la web): nombre, latitud y longitud. */
    public static final List<String[]> PUNTOS_QUITO = Collections.unmodifiableList(Arrays.asList(
            new String[]{"Parque La Carolina", "-0.1807", "-78.4844"},
            new String[]{"Centro Histórico (Plaza Grande)", "-0.2201", "-78.5123"},
            new String[]{"Universidad Central del Ecuador", "-0.1996", "-78.5048"},
            new String[]{"Quicentro Sur", "-0.2843", "-78.5432"},
            new String[]{"Cumbayá (parque central)", "-0.2006", "-78.4317"}));

    private final AgenciaActivity vista;
    private final AgenciaRestService servicio;
    private final SesionModelo sesion;

    public AgenciaControlador(AgenciaActivity vista, AgenciaRestService servicio, SesionModelo sesion) {
        this.vista = vista;
        this.servicio = servicio;
        this.sesion = sesion;
    }

    public void cargarAgencias() {
        llamar(vista, () -> servicio.listarAgencias(sesion.getToken()), vista::mostrarAgencias);
    }

    public void calcularRuta(String codigoAgencia, String latitud, String longitud) {
        final String agencia = codigoAgencia == null ? "" : codigoAgencia.trim().toUpperCase(Locale.ROOT);
        final BigDecimal lat;
        final BigDecimal lon;
        try {
            if (agencia.isEmpty()) {
                throw new IllegalArgumentException("Elige la agencia de destino.");
            }
            lat = Validacion.coordenada(latitud, "la latitud");
            lon = Validacion.coordenada(longitud, "la longitud");
            Validacion.rangoCoordenadas(lat, lon);
        } catch (IllegalArgumentException ex) {
            vista.mostrarMensaje(ex.getMessage(), true);
            return;
        }
        llamar(vista, () -> servicio.calcularRuta(sesion.getToken(), agencia, lat, lon), vista::mostrarRuta);
    }
}
