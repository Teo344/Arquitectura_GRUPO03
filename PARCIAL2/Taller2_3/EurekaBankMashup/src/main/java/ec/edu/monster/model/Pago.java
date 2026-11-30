package ec.edu.monster.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Tabla pagos (script 11): un pago con QR ya confirmado. Cada pago genera dos movimientos en la
 * tabla movimiento: 011 (débito en la cuenta origen) y 012 (crédito en la cuenta del comercio);
 * sus números quedan en movDebito y movCredito. Dueña: Persona C.
 */
@Entity
@Table(name = "pagos")
public class Pago {

    public static final String PENDIENTE = "PENDIENTE";
    public static final String COMPLETADO = "COMPLETADO";
    public static final String RECHAZADO = "RECHAZADO";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pago")
    private Long id;

    /** Número de comprobante, p. ej. PQR-20261130-K7M2QX. */
    @Column(name = "referencia", length = 50, nullable = false)
    private String referencia;

    @ManyToOne(optional = false)
    @JoinColumn(name = "codigo_cliente")
    private Cliente cliente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cuenta_origen")
    private Cuenta cuentaOrigen;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_establecimiento")
    private Establecimiento establecimiento;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_qr")
    private CodigoQR qr;

    @Column(name = "importe", precision = 15, scale = 2, nullable = false)
    private BigDecimal importe;

    /** Código ISO de la moneda de la cuenta origen (PEN o USD). */
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "moneda", length = 3, nullable = false)
    private String moneda;

    /** PENDIENTE, COMPLETADO o RECHAZADO. */
    @Column(name = "estado", length = 20, nullable = false)
    private String estado;

    @Column(name = "clave_idempotencia", length = 64, nullable = false)
    private String claveIdempotencia;

    /** int_movinumero del movimiento 011 en la cuenta origen. */
    @Column(name = "mov_debito")
    private Integer movDebito;

    /** int_movinumero del movimiento 012 en la cuenta del comercio. */
    @Column(name = "mov_credito")
    private Integer movCredito;

    @Column(name = "fecha_pago")
    private LocalDateTime fechaPago;

    @Column(name = "fecha_creacion", insertable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    protected Pago() {
    }

    /** Pago COMPLETADO con los números de sus dos movimientos. */
    public Pago(String referencia, Cliente cliente, Cuenta cuentaOrigen, CodigoQR qr, BigDecimal importe,
                String claveIdempotencia, int movDebito, int movCredito) {
        this.referencia = referencia;
        this.cliente = cliente;
        this.cuentaOrigen = cuentaOrigen;
        this.establecimiento = qr.getEstablecimiento();
        this.qr = qr;
        this.importe = importe;
        this.moneda = cuentaOrigen.getMoneda().getCodigoIso();
        this.estado = COMPLETADO;
        this.claveIdempotencia = claveIdempotencia;
        this.movDebito = movDebito;
        this.movCredito = movCredito;
        this.fechaPago = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getReferencia() {
        return referencia;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Cuenta getCuentaOrigen() {
        return cuentaOrigen;
    }

    public Establecimiento getEstablecimiento() {
        return establecimiento;
    }

    public CodigoQR getQr() {
        return qr;
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public String getMoneda() {
        return moneda;
    }

    public String getEstado() {
        return estado;
    }

    public String getClaveIdempotencia() {
        return claveIdempotencia;
    }

    public Integer getMovDebito() {
        return movDebito;
    }

    public Integer getMovCredito() {
        return movCredito;
    }

    public LocalDateTime getFechaPago() {
        return fechaPago;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
}
