package ec.edu.monster.modelo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Plano del estadio para un partido: todos sus asientos agrupados por localidad (sector) y fila.
 *
 * @author Antonio Revilla
 */
public class PlanoModelo {

    private final PartidoModelo partido;
    private final List<AsientoModelo> asientos;

    public PlanoModelo(PartidoModelo partido, List<AsientoModelo> asientos) {
        this.partido = partido;
        this.asientos = asientos;
    }

    public PartidoModelo getPartido() {
        return partido;
    }

    public List<AsientoModelo> getAsientos() {
        return asientos;
    }

    /** Sectores en el orden del servidor (por localidad), cada uno con sus filas A, B, C... */
    public List<SectorModelo> getSectores() {
        Map<String, Map<String, List<AsientoModelo>>> porLocalidad = new LinkedHashMap<>();
        Map<String, AsientoModelo> primero = new LinkedHashMap<>();
        for (AsientoModelo asiento : asientos) {
            primero.putIfAbsent(asiento.getCodLocalidad(), asiento);
            porLocalidad.computeIfAbsent(asiento.getCodLocalidad(), k -> new LinkedHashMap<>())
                    .computeIfAbsent(asiento.getFila(), k -> new ArrayList<>()).add(asiento);
        }
        List<SectorModelo> sectores = new ArrayList<>();
        for (Map.Entry<String, Map<String, List<AsientoModelo>>> e : porLocalidad.entrySet()) {
            AsientoModelo muestra = primero.get(e.getKey());
            sectores.add(new SectorModelo(e.getKey(), muestra.getCodigoFifa(), muestra.getLocalidad(),
                    new ArrayList<>(e.getValue().values())));
        }
        return sectores;
    }

    /** El sector con ese código FIFA, o null (para ubicarlo alrededor de la cancha). */
    public SectorModelo sector(String codigoFifa) {
        return getSectores().stream().filter(s -> codigoFifa.equals(s.getCodigoFifa())).findFirst().orElse(null);
    }

    public long getLibres() {
        return asientos.stream().filter(AsientoModelo::isLibre).count();
    }

    public long getVendidos() {
        return asientos.stream().filter(AsientoModelo::isVendido).count();
    }

    /** Asientos que están en mi carrito. */
    public List<AsientoModelo> getMios() {
        return asientos.stream().filter(AsientoModelo::isReservadoPorMi).collect(Collectors.toList());
    }

    /** Asientos vendidos del partido, en el orden del plano (localidad, fila y número). */
    public List<AsientoModelo> getAsientosVendidos() {
        return asientos.stream().filter(AsientoModelo::isVendido).collect(Collectors.toList());
    }
}
