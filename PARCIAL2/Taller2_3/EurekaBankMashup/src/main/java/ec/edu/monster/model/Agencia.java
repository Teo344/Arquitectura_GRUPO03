package ec.edu.monster.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Tabla agencias (script 12). Dueña: Persona B.
 *
 * <p>MySQL guarda las agencias y sus coordenadas; OSRM calcula las rutas desde el navegador.
 * El estado es ACTIVA o INACTIVA: solo las activas se muestran en el mapa (MAP02, MAP04).
 * La tabla no tiene CHECK de rango en latitud y longitud a propósito: las coordenadas
 * inválidas las filtra {@code AgenciaService} (MAP12).
 */
@Entity
@Table(name = "agencias")
public class Agencia {

    public static final String ACTIVA = "ACTIVA";
    public static final String INACTIVA = "INACTIVA";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_agencia")
    private Long id;

    @Column(name = "codigo", length = 15, nullable = false)
    private String codigo;

    @Column(name = "nombre", length = 100, nullable = false)
    private String nombre;

    @Column(name = "direccion", length = 200, nullable = false)
    private String direccion;

    @Column(name = "ciudad", length = 80, nullable = false)
    private String ciudad;

    @Column(name = "provincia", length = 80, nullable = false)
    private String provincia;

    @Column(name = "telefono", length = 20)
    private String telefono;

    @Column(name = "correo", length = 120)
    private String correo;

    @Column(name = "latitud", precision = 10, scale = 7, nullable = false)
    private BigDecimal latitud;

    @Column(name = "longitud", precision = 10, scale = 7, nullable = false)
    private BigDecimal longitud;

    @Column(name = "horario", length = 150)
    private String horario;

    @Column(name = "servicios", length = 500)
    private String servicios;

    /** ACTIVA o INACTIVA (VARCHAR con CHECK en la tabla). */
    @Column(name = "estado", length = 10, nullable = false)
    private String estado;

    @Column(name = "fecha_registro", insertable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    public Agencia() {
    }

    public boolean isActiva() {
        return ACTIVA.equals(estado);
    }

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public String getProvincia() {
        return provincia;
    }

    public void setProvincia(String provincia) {
        this.provincia = provincia;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public BigDecimal getLatitud() {
        return latitud;
    }

    public void setLatitud(BigDecimal latitud) {
        this.latitud = latitud;
    }

    public BigDecimal getLongitud() {
        return longitud;
    }

    public void setLongitud(BigDecimal longitud) {
        this.longitud = longitud;
    }

    public String getHorario() {
        return horario;
    }

    public void setHorario(String horario) {
        this.horario = horario;
    }

    public String getServicios() {
        return servicios;
    }

    public void setServicios(String servicios) {
        this.servicios = servicios;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }
}
