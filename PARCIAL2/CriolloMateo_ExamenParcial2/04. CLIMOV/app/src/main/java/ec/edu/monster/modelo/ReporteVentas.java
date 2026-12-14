package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.util.List;

/**
 * Resumen de ventas de un partido por localidad.
 *
 * @author Mateo Criollo
 */
public record ReporteVentas(String partidoCodigo, String partido, String fechaHora, String estadio,
        List<ReporteVentas.Fila> localidades, int totalVendidos, BigDecimal totalRecaudado) {

    public record Fila(String localidad, int vendidos, BigDecimal totalRecaudado) {
    }
}
