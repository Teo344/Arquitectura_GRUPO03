package ec.edu.monster.integracion;

import ec.edu.monster.modelo.Ruta;
import ec.edu.monster.servicios.ExcepcionServicio;
import java.util.List;

/**
 * Proveedor de rutas en auto entre dos puntos (OSRM hoy; uno falso en las pruebas).
 *
 * @author carlo
 */
public interface ProveedorRutas {

    /**
     * Alternativas de ruta (la primera es la recomendada por el proveedor).
     *
     * @throws ExcepcionServicio EXT-002 si el servicio no responde o no encuentra ruta
     */
    List<Ruta.Alternativa> calcular(double latitudOrigen, double longitudOrigen,
            double latitudDestino, double longitudDestino) throws ExcepcionServicio;

    String nombre();
}
