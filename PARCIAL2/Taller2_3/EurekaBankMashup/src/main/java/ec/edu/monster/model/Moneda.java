package ec.edu.monster.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Tabla moneda (script 01 de TG.2.1): 01 = Soles (PEN), 02 = Dólares (USD). Solo lectura. */
@Entity
@Table(name = "moneda")
public class Moneda {

    public static final String SOLES = "01";
    public static final String DOLARES = "02";

    @Id
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "chr_monecodigo", length = 2)
    private String codigo;

    @Column(name = "vch_monedescripcion", length = 20, nullable = false)
    private String descripcion;

    /** Código ISO 4217 que entiende la API Frankfurter (PEN o USD). */
    public String getCodigoIso() {
        return DOLARES.equals(codigo) ? "USD" : "PEN";
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
