package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.util.List;

/**
 * Resumen de Ventas de un Partido: una fila por localidad y los totales.
 *
 * @author Antonio Revilla
 */
public class ReporteModelo {

    private final PartidoModelo partido;
    private final List<ResumenVentaModelo> filas;
    private final int totalBoletos;
    private final BigDecimal totalRecaudado;

    public ReporteModelo(PartidoModelo partido, List<ResumenVentaModelo> filas, int totalBoletos,
            BigDecimal totalRecaudado) {
        this.partido = partido;
        this.filas = filas;
        this.totalBoletos = totalBoletos;
        this.totalRecaudado = totalRecaudado;
    }

    public PartidoModelo getPartido() {
        return partido;
    }

    public List<ResumenVentaModelo> getFilas() {
        return filas;
    }

    public int getTotalBoletos() {
        return totalBoletos;
    }

    public BigDecimal getTotalRecaudado() {
        return totalRecaudado;
    }
}
