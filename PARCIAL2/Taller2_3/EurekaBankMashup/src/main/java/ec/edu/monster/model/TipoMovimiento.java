package ec.edu.monster.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Tabla tipomovimiento. Códigos existentes: 001 Apertura, 002 Cancelar, 003 Depósito,
 * 004 Retiro, 005 Interés, 006 Mantenimiento, 007 ITF, 008/009 Transferencia, 010 Cargo.
 * El taller agrega 011 Pago QR (SALIDA) y 012 Cobro QR (INGRESO) en bdd/mysql/11_pagos_qr.sql.
 */
@Entity
@Table(name = "tipomovimiento")
public class TipoMovimiento {

    public static final String APERTURA = "001";
    public static final String DEPOSITO = "003";
    public static final String RETIRO = "004";
    public static final String PAGO_QR = "011";
    public static final String COBRO_QR = "012";

    @Id
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "chr_tipocodigo", length = 3)
    private String codigo;

    @Column(name = "vch_tipodescripcion", length = 40, nullable = false)
    private String descripcion;

    /** INGRESO o SALIDA. */
    @Column(name = "vch_tipoaccion", length = 10, nullable = false)
    private String accion;

    @Column(name = "vch_tipoestado", length = 15, nullable = false)
    private String estado;

    public boolean isIngreso() {
        return "INGRESO".equals(accion);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getAccion() {
        return accion;
    }

    public String getEstado() {
        return estado;
    }
}
