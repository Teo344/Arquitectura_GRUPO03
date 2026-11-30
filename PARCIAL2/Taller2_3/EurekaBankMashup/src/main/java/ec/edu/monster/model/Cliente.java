package ec.edu.monster.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Tabla cliente. Su código (chr_cliecodigo, CHAR(5), p. ej. "00005") es el que guarda la sesión
 * web en SesionUsuario.getCodigoCliente(). chr_cliedni es CHAR(8): no cabe un RUC (13).
 */
@Entity
@Table(name = "cliente")
public class Cliente {

    @Id
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "chr_cliecodigo", length = 5)
    private String codigo;

    @Column(name = "vch_cliepaterno", length = 25, nullable = false)
    private String paterno;

    @Column(name = "vch_cliematerno", length = 25, nullable = false)
    private String materno;

    @Column(name = "vch_clienombre", length = 30, nullable = false)
    private String nombre;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "chr_cliedni", length = 8, nullable = false)
    private String dni;

    @Column(name = "vch_clieciudad", length = 30, nullable = false)
    private String ciudad;

    @Column(name = "vch_cliedireccion", length = 50, nullable = false)
    private String direccion;

    @Column(name = "vch_clietelefono", length = 20)
    private String telefono;

    @Column(name = "vch_clieemail", length = 50)
    private String email;

    /** "ERIC GUSTAVO CORONEL" */
    public String getNombreCompleto() {
        return nombre + " " + paterno + (materno == null || materno.isBlank() ? "" : " " + materno);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getPaterno() {
        return paterno;
    }

    public String getMaterno() {
        return materno;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDni() {
        return dni;
    }

    public String getCiudad() {
        return ciudad;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getEmail() {
        return email;
    }
}
