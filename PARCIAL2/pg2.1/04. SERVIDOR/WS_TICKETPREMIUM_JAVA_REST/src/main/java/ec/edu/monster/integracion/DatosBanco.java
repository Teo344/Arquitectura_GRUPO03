package ec.edu.monster.integracion;

import java.math.BigDecimal;
import java.util.List;

/**
 * Lo que responde el Banco (los campos de su JSON).
 *
 * @author carlo
 */
public final class DatosBanco {

    private DatosBanco() {
    }

    public static class Motivo {

        public String codigo;
        public String descripcion;
    }

    public static class Evaluacion {

        public String cedula;
        public String cliente;
        public boolean sujetoCredito;
        public BigDecimal promedioDepositos;
        public BigDecimal promedioRetiros;
        public BigDecimal montoMaximo;
        public List<Motivo> motivos;
    }

    public static class Cuota {

        public int numero;
        public BigDecimal valorCuota;
        public BigDecimal interesPagado;
        public BigDecimal capitalPagado;
        public BigDecimal saldo;
        public String fechaPago;
        public boolean pagada;
        public String fechaCancelacion;
    }

    /** Crédito o simulación (codigo 0). */
    public static class Credito {

        public int codigo;
        public String cedula;
        public String cliente;
        public BigDecimal monto;
        public int plazoMeses;
        public BigDecimal tasaAnual;
        public BigDecimal cuota;
        public String fechaAprobacion;
        public String estado;
        public String referencia;
        public BigDecimal totalIntereses;
        public BigDecimal totalPagar;
        public int cuotasPagadas;
        public BigDecimal saldoPendiente;
        public List<Cuota> cuotas;
    }

    public static class Cuenta {

        public String numero;
        public String tipo;
        public BigDecimal saldo;
    }

    public static class Cobro {

        public String token;
        public String cuentaDestino;
        public String beneficiario;
        public BigDecimal importe;
        public String concepto;
        public String referencia;
        public String estado;
        public String fechaCreacion;
        public String fechaVencimiento;
        public String fechaPago;
        public String contenidoQr;
    }

    public static class Pago {

        public String token;
        public String cuentaOrigen;
        public BigDecimal importe;
        public String fecha;
        public BigDecimal saldoCuentaOrigen;
        public boolean repetido;
    }
}
