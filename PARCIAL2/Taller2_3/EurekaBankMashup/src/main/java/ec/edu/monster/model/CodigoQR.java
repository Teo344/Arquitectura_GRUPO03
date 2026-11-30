package ec.edu.monster.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Tabla codigos_qr (script 11). El QR impreso solo lleva el token opaco (UUID): el comercio,
 * el estado y la expiración se consultan aquí y el cliente escribe el importe. Dueña: Persona C.
 */
@Entity
@Table(name = "codigos_qr")
public class CodigoQR {

    public static final String ACTIVO = "ACTIVO";
    public static final String INACTIVO = "INACTIVO";

    /** Prefijo del contenido del QR: EUREKABANK|PAY|&lt;token&gt;. */
    public static final String PREFIJO_CONTENIDO = "EUREKABANK|PAY|";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_qr")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_establecimiento")
    private Establecimiento establecimiento;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "token", length = 36, nullable = false)
    private String token;

    /** ACTIVO o INACTIVO. */
    @Column(name = "estado", length = 20, nullable = false)
    private String estado;

    @Column(name = "fecha_creacion", insertable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    /** null = no expira. */
    @Column(name = "fecha_expiracion")
    private LocalDateTime fechaExpiracion;

    protected CodigoQR() {
    }

    public CodigoQR(Establecimiento establecimiento, String token, LocalDateTime fechaExpiracion) {
        this.establecimiento = establecimiento;
        this.token = token;
        this.estado = ACTIVO;
        this.fechaExpiracion = fechaExpiracion;
    }

    public boolean isActivo() {
        return ACTIVO.equals(estado);
    }

    public boolean isExpirado() {
        return fechaExpiracion != null && fechaExpiracion.isBefore(LocalDateTime.now());
    }

    /** Texto que se codifica en la imagen QR. */
    public String getContenido() {
        return PREFIJO_CONTENIDO + token;
    }

    public Long getId() {
        return id;
    }

    public Establecimiento getEstablecimiento() {
        return establecimiento;
    }

    public String getToken() {
        return token;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public LocalDateTime getFechaExpiracion() {
        return fechaExpiracion;
    }
}
