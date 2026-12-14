package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Una zona del mapa del estadio: una localidad de la Federación con su precio y
 * sus asientos. indice es el número final del código (L-PAR-001-3 → 3), con el
 * que cada cliente ubica la zona alrededor de la cancha.
 *
 * @author Mateo Criollo
 */
public record ZonaEstadio(String codigo, int indice, String descripcion, BigDecimal precio, int disponibilidad,
        List<AsientoMapa> asientos) {

    /** Agrupa los asientos del mapa por localidad, en el orden en que llegan. */
    public static List<ZonaEstadio> agrupar(MapaEstadio mapa, List<LocalidadFifa> localidades) {
        Map<String, List<AsientoMapa>> porLocalidad = new LinkedHashMap<>();
        for (AsientoMapa a : mapa.asientos()) {
            porLocalidad.computeIfAbsent(a.localidadFifa(), k -> new ArrayList<>()).add(a);
        }
        List<ZonaEstadio> zonas = new ArrayList<>();
        porLocalidad.forEach((codigo, asientos) -> {
            // Una localidad agotada no viene en /localidades: queda sin precio y con 0 libres
            LocalidadFifa loc = localidades.stream().filter(l -> l.codigo().equals(codigo)).findFirst().orElse(null);
            int indice = Integer.parseInt(codigo.substring(codigo.lastIndexOf('-') + 1));
            zonas.add(new ZonaEstadio(codigo, indice, asientos.get(0).localidad(),
                    loc == null ? null : loc.precio(), loc == null ? 0 : loc.disponibilidad(), asientos)); // sin List.copyOf: no existe en Android 7 (minSdk 24)
        });
        return zonas;
    }
}
