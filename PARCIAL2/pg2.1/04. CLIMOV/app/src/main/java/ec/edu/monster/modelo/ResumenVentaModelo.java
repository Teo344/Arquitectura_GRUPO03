package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Fila del reporte: localidad, asientos, boletos vendidos, reservados y total recaudado.
 *
 * @author Antonio Revilla
 */
public class ResumenVentaModelo {

    private final String localidad;
    private final int asientos;
    private final int vendidos;
    private final int reservados;
    private final BigDecimal totalRecaudado;

    public ResumenVentaModelo(String localidad, int asientos, int vendidos, int reservados,
            BigDecimal totalRecaudado) {
        this.localidad = localidad;
        this.asientos = asientos;
        this.vendidos = vendidos;
        this.reservados = reservados;
        this.totalRecaudado = totalRecaudado;
    }

    public String getLocalidad() {
        return localidad;
    }

    public int getAsientos() {
        return asientos;
    }

    public int getVendidos() {
        return vendidos;
    }

    public int getReservados() {
        return reservados;
    }

    public BigDecimal getTotalRecaudado() {
        return totalRecaudado;
    }
}
