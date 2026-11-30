package ec.edu.monster.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Tabla cuenta.
 *
 * <p>Reglas del esquema que hay que respetar al registrar movimientos:
 * <ul>
 *   <li>dec_cuensaldo &gt;= 0 (CHECK en la tabla).</li>
 *   <li>int_cuencontmov = número del último movimiento: el constructor de Movimiento llama a
 *       {@link #siguienteNumeroMovimiento()}, que incrementa el contador.</li>
 *   <li>Solo se opera con cuentas en estado ACTIVO.</li>
 *   <li>Para cambiar el saldo, leer la cuenta con LockModeType.PESSIMISTIC_WRITE dentro de una
 *       transacción (JpaUtil.enTransaccion).</li>
 * </ul>
 */
@Entity
@Table(name = "cuenta")
public class Cuenta {

    public static final String ACTIVO = "ACTIVO";

    @Id
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "chr_cuencodigo", length = 8)
    private String codigo;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "chr_monecodigo", nullable = false)
    private Moneda moneda;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chr_sucucodigo", nullable = false)
    private Sucursal sucursal;

    /** Empleado que creó la cuenta (tabla empleado; no se mapea como entidad). */
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "chr_emplcreacuenta", length = 4, nullable = false)
    private String empleadoCreacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chr_cliecodigo", nullable = false)
    private Cliente cliente;

    @Column(name = "dec_cuensaldo", precision = 12, scale = 2, nullable = false)
    private BigDecimal saldo;

    @Column(name = "dtt_cuenfechacreacion", nullable = false)
    private LocalDate fechaCreacion;

    @Column(name = "vch_cuenestado", length = 15, nullable = false)
    private String estado;

    @Column(name = "int_cuencontmov", nullable = false)
    private int contadorMovimientos;

    /** Clave de 6 dígitos de la cuenta (legado). No se muestra en pantalla. */
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "chr_cuenclave", length = 6, nullable = false)
    private String clave;

    public boolean isActiva() {
        return ACTIVO.equals(estado);
    }

    /** Incrementa int_cuencontmov y devuelve el número para el nuevo movimiento. */
    public int siguienteNumeroMovimiento() {
        contadorMovimientos++;
        return contadorMovimientos;
    }

    public String getCodigo() {
        return codigo;
    }

    public Moneda getMoneda() {
        return moneda;
    }

    public Sucursal getSucursal() {
        return sucursal;
    }

    public String getEmpleadoCreacion() {
        return empleadoCreacion;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public void setSaldo(BigDecimal saldo) {
        this.saldo = saldo;
    }

    public LocalDate getFechaCreacion() {
        return fechaCreacion;
    }

    public String getEstado() {
        return estado;
    }

    public int getContadorMovimientos() {
        return contadorMovimientos;
    }
}
