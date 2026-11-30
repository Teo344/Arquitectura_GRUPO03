package ec.edu.monster.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Tabla sucursal. int_sucucontcuenta es el contador para numerar las cuentas nuevas. */
@Entity
@Table(name = "sucursal")
public class Sucursal {

    @Id
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "chr_sucucodigo", length = 3)
    private String codigo;

    @Column(name = "vch_sucunombre", length = 50, nullable = false)
    private String nombre;

    @Column(name = "vch_sucuciudad", length = 30, nullable = false)
    private String ciudad;

    @Column(name = "vch_sucudireccion", length = 50)
    private String direccion;

    @Column(name = "int_sucucontcuenta", nullable = false)
    private int contadorCuentas;

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCiudad() {
        return ciudad;
    }

    public String getDireccion() {
        return direccion;
    }

    public int getContadorCuentas() {
        return contadorCuentas;
    }
}
