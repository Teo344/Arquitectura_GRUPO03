package ec.edu.monster.controlador;

import ec.edu.monster.modelo.AgenciaModelo;
import ec.edu.monster.modelo.RutaModelo;
import ec.edu.monster.servicio.ClienteRESTEureka;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

/** Agencias (RF-11) y ruta hasta una agencia (RF-12), calculada por el servidor con OSRM. */
public class AgenciaControlador {

    /** Puntos conocidos de Quito para elegir el origen sin escribir coordenadas. */
    public record PuntoConocido(String nombre, BigDecimal latitud, BigDecimal longitud) {
    }

    public static final List<PuntoConocido> PUNTOS_QUITO = List.of(
            new PuntoConocido("Parque La Carolina", new BigDecimal("-0.1807"), new BigDecimal("-78.4844")),
            new PuntoConocido("Centro Historico (Plaza Grande)", new BigDecimal("-0.2201"), new BigDecimal("-78.5123")),
            new PuntoConocido("Universidad Central del Ecuador", new BigDecimal("-0.1996"), new BigDecimal("-78.5048")),
            new PuntoConocido("Quicentro Sur", new BigDecimal("-0.2843"), new BigDecimal("-78.5432")),
            new PuntoConocido("Cumbaya (parque central)", new BigDecimal("-0.2006"), new BigDecimal("-78.4317")));

    private final ClienteRESTEureka clienteWs;

    public AgenciaControlador(ClienteRESTEureka clienteWs) {
        this.clienteWs = clienteWs;
    }

    public List<AgenciaModelo> listarAgencias() {
        return clienteWs.listarAgencias();
    }

    public RutaModelo calcularRuta(String codigoAgencia, BigDecimal latitud, BigDecimal longitud) {
        String codigo = codigoAgencia == null ? "" : codigoAgencia.trim().toUpperCase(Locale.ROOT);
        if (codigo.isEmpty()) {
            throw new IllegalArgumentException("Escriba el código de la agencia, por ejemplo AGE001.");
        }
        if (latitud == null || longitud == null || latitud.abs().compareTo(BigDecimal.valueOf(90)) > 0
                || longitud.abs().compareTo(BigDecimal.valueOf(180)) > 0) {
            throw new IllegalArgumentException("La latitud debe estar entre -90 y 90, y la longitud entre -180 y 180.");
        }
        return clienteWs.calcularRuta(codigo, latitud, longitud);
    }
}
