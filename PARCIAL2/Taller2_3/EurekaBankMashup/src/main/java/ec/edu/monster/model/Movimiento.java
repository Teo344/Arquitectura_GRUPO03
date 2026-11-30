package ec.edu.monster.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Tabla movimiento. dec_moviimporte siempre es POSITIVO (CHECK &gt; 0): el signo lo da
 * tipo.accion (INGRESO o SALIDA). Las operaciones que hace el cliente en la web usan el
 * empleado {@link #EMPLEADO_INTERNET} ("9999 Internet", ya existe en el script 02).
 */
@Entity
@Table(name = "movimiento")
public class Movimiento {

    public static final String EMPLEADO_INTERNET = "9999";

    @EmbeddedId
    private MovimientoId id;

    @MapsId("cuentaCodigo")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chr_cuencodigo")
    private Cuenta cuenta;

    @Column(name = "dtt_movifecha", nullable = false)
    private LocalDate fecha;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "chr_emplcodigo", length = 4, nullable = false)
    private String empleado;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "chr_tipocodigo", nullable = false)
    private TipoMovimiento tipo;

    @Column(name = "dec_moviimporte", precision = 12, scale = 2, nullable = false)
    private BigDecimal importe;

    /** Cuenta de la otra parte (transferencias, pagos QR) o null. */
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "chr_cuenreferencia", length = 8)
    private String cuentaReferencia;

    protected Movimiento() {
    }

    /**
     * Movimiento nuevo de la cuenta, que debe estar bloqueada con PESSIMISTIC_WRITE: toma el
     * siguiente número del contador int_cuencontmov. El saldo lo actualiza quien lo llama.
     */
    public Movimiento(Cuenta cuenta, TipoMovimiento tipo, BigDecimal importe, String empleado,
                      String cuentaReferencia) {
        this.cuenta = cuenta;
        this.id = new MovimientoId(cuenta.getCodigo(), cuenta.siguienteNumeroMovimiento());
        this.tipo = tipo;
        this.importe = importe;
        this.empleado = empleado;
        this.cuentaReferencia = cuentaReferencia;
        this.fecha = LocalDate.now();
    }

    public MovimientoId getId() {
        return id;
    }

    public int getNumero() {
        return id.getNumero();
    }

    public Cuenta getCuenta() {
        return cuenta;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public String getEmpleado() {
        return empleado;
    }

    public TipoMovimiento getTipo() {
        return tipo;
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public String getCuentaReferencia() {
        return cuentaReferencia;
    }
}
