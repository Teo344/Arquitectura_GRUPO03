package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.util.List;

/**
 * Crédito directo del banco con su tabla de amortización. referencia: la factura que se pagó con él.
 * estado: ACTIVO o CANCELADO.
 *
 * @author Antonio Revilla
 */
public class CreditoModelo {

    private final int codigo;
    private final String cedula;
    private final String cliente;
    private final BigDecimal monto;
    private final int plazoMeses;
    private final BigDecimal tasaAnual;
    private final BigDecimal cuota;
    private final String fechaAprobacion;
    private final String estado;
    private final String referencia;
    private final BigDecimal totalIntereses;
    private final BigDecimal totalPagar;
    private final int cuotasPagadas;
    private final BigDecimal saldoPendiente;
    private final List<CuotaModelo> cuotas;

    public CreditoModelo(int codigo, String cedula, String cliente, BigDecimal monto, int plazoMeses,
            BigDecimal tasaAnual, BigDecimal cuota, String fechaAprobacion, String estado, String referencia,
            BigDecimal totalIntereses, BigDecimal totalPagar, int cuotasPagadas, BigDecimal saldoPendiente,
            List<CuotaModelo> cuotas) {
        this.codigo = codigo;
        this.cedula = cedula;
        this.cliente = cliente;
        this.monto = monto;
        this.plazoMeses = plazoMeses;
        this.tasaAnual = tasaAnual;
        this.cuota = cuota;
        this.fechaAprobacion = fechaAprobacion;
        this.estado = estado;
        this.referencia = referencia;
        this.totalIntereses = totalIntereses;
        this.totalPagar = totalPagar;
        this.cuotasPagadas = cuotasPagadas;
        this.saldoPendiente = saldoPendiente;
        this.cuotas = cuotas == null ? List.of() : List.copyOf(cuotas);
    }

    public int getCodigo() {
        return codigo;
    }

    public String getCedula() {
        return cedula;
    }

    public String getCliente() {
        return cliente;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public int getPlazoMeses() {
        return plazoMeses;
    }

    public BigDecimal getTasaAnual() {
        return tasaAnual;
    }

    public BigDecimal getCuota() {
        return cuota;
    }

    public String getFechaAprobacion() {
        return fechaAprobacion;
    }

    public String getEstado() {
        return estado;
    }

    public String getReferencia() {
        return referencia;
    }

    public BigDecimal getTotalIntereses() {
        return totalIntereses;
    }

    public BigDecimal getTotalPagar() {
        return totalPagar;
    }

    public int getCuotasPagadas() {
        return cuotasPagadas;
    }

    public BigDecimal getSaldoPendiente() {
        return saldoPendiente;
    }

    public List<CuotaModelo> getCuotas() {
        return cuotas;
    }

    public boolean isActivo() {
        return "ACTIVO".equals(estado);
    }

    /** La siguiente cuota por pagar (el banco las cobra en orden), o null si ya no queda ninguna. */
    public CuotaModelo getProximaCuota() {
        for (CuotaModelo cuota : cuotas) {
            if (!cuota.isPagada()) {
                return cuota;
            }
        }
        return null;
    }
}
