package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Reporte "Resumen de Ventas de un Partido": por localidad, boletos vendidos y
 * total recaudado (precio de los boletos de facturas emitidas).
 *
 * @author Mateo Criollo
 */
public record ReporteVentas(String partidoCodigo, String partido, LocalDateTime fechaHora, String estadio,
        List<Fila> localidades, int totalVendidos, BigDecimal totalRecaudado) {

    public record Fila(String localidad, int vendidos, BigDecimal totalRecaudado) {
    }
}
