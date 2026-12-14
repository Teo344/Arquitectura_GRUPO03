package ec.edu.monster.modelo;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Plantilla del estadio para un partido (mashup del enunciado).
 *
 * @author Mateo Criollo
 */
public record MapaEstadio(String partidoCodigo, String partido, LocalDateTime fechaHora, String estadio,
        String ciudad, int libres, int reservados, int vendidos, List<AsientoMapa> asientos) {
}
