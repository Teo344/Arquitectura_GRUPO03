package ec.edu.monster.controlador;

import ec.edu.monster.modelo.AgenciaModelo;
import ec.edu.monster.servicio.ClienteRESTEureka;
import ec.edu.monster.vista.AgenciaVista;
import java.math.BigDecimal;
import java.util.List;

/**
 * Agencias activas (RF-11) y ruta hasta una de ellas (RF-12). La ruta la calcula el servidor con OSRM; el escritorio
 * solo dibuja en el mapa las teselas de OpenStreetMap y la línea que recibe.
 */
public class AgenciaControlador extends ControladorBase {

    /** Punto de origen: uno conocido de Quito o las coordenadas escritas a mano (latitud y longitud nulas). */
    public record PuntoOrigen(String nombre, BigDecimal latitud, BigDecimal longitud) {

        public boolean esManual() {
            return latitud == null;
        }

        @Override
        public String toString() {
            return nombre;
        }
    }

    public static final List<PuntoOrigen> PUNTOS_QUITO = List.of(
            new PuntoOrigen("Parque La Carolina", new BigDecimal("-0.1807"), new BigDecimal("-78.4844")),
            new PuntoOrigen("Centro Histórico (Plaza Grande)", new BigDecimal("-0.2201"), new BigDecimal("-78.5123")),
            new PuntoOrigen("Universidad Central del Ecuador", new BigDecimal("-0.1996"), new BigDecimal("-78.5048")),
            new PuntoOrigen("Quicentro Sur", new BigDecimal("-0.2843"), new BigDecimal("-78.5432")),
            new PuntoOrigen("Cumbayá (parque central)", new BigDecimal("-0.2006"), new BigDecimal("-78.4317")),
            new PuntoOrigen("Otro punto: escribir latitud y longitud", null, null));

    private final AgenciaVista vista;
    private final ClienteRESTEureka clienteRest;

    public AgenciaControlador(AgenciaVista vista, ClienteRESTEureka clienteRest) {
        this.vista = vista;
        this.clienteRest = clienteRest;
    }

    public void listarAgencias() {
        llamar(vista, () -> clienteRest.listarAgencias(), vista::mostrarAgencias);
    }

    public void calcularRuta(AgenciaModelo agencia, PuntoOrigen origen, String latitud, String longitud) {
        BigDecimal[] punto = new BigDecimal[2];
        if (!validar(vista, () -> {
            if (agencia == null) {
                throw new IllegalArgumentException("Elige una agencia de la lista o del mapa.");
            }
            if (origen == null) {
                throw new IllegalArgumentException("Elige el punto de origen.");
            }
            punto[0] = origen.esManual() ? coordenada(latitud, "La latitud", 90) : origen.latitud();
            punto[1] = origen.esManual() ? coordenada(longitud, "La longitud", 180) : origen.longitud();
        })) {
            return;
        }
        llamar(vista, () -> clienteRest.calcularRuta(agencia.codigo(), punto[0], punto[1]), vista::mostrarRuta);
    }

    private static BigDecimal coordenada(String texto, String nombre, int limite) {
        String valor = texto == null ? "" : texto.trim().replace(',', '.');
        try {
            BigDecimal numero = new BigDecimal(valor);
            if (numero.abs().compareTo(BigDecimal.valueOf(limite)) <= 0) {
                return numero;
            }
        } catch (NumberFormatException ignorada) {
            // Se informa abajo con el mismo mensaje
        }
        throw new IllegalArgumentException(nombre + " debe ser un número entre -" + limite + " y " + limite
                + " (por ejemplo -0.1807 y -78.4844 en Quito).");
    }
}
