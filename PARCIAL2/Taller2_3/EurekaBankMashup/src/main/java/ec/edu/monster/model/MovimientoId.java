package ec.edu.monster.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Clave compuesta de movimiento: (chr_cuencodigo, int_movinumero). */
@Embeddable
public class MovimientoId implements Serializable {

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "chr_cuencodigo", length = 8)
    private String cuentaCodigo;

    @Column(name = "int_movinumero")
    private int numero;

    protected MovimientoId() {
    }

    public MovimientoId(String cuentaCodigo, int numero) {
        this.cuentaCodigo = cuentaCodigo;
        this.numero = numero;
    }

    public String getCuentaCodigo() {
        return cuentaCodigo;
    }

    public int getNumero() {
        return numero;
    }

    @Override
    public boolean equals(Object otro) {
        return otro instanceof MovimientoId id && numero == id.numero
                && Objects.equals(cuentaCodigo, id.cuentaCodigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cuentaCodigo, numero);
    }
}
