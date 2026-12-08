package ec.edu.monster.modelo;

import java.math.BigDecimal;

/** Agencia activa de EurekaBank con coordenadas válidas (RF-11). */
public class AgenciaModelo {

    private final String codigo;
    private final String nombre;
    private final String direccion;
    private final String ciudad;
    private final String telefono;
    private final String correo;
    private final BigDecimal latitud;
    private final BigDecimal longitud;
    private final String horario;
    private final String servicios;

    public AgenciaModelo(String codigo, String nombre, String direccion, String ciudad, String telefono,
            String correo, BigDecimal latitud, BigDecimal longitud, String horario, String servicios) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.direccion = direccion;
        this.ciudad = ciudad;
        this.telefono = telefono;
        this.correo = correo;
        this.latitud = latitud;
        this.longitud = longitud;
        this.horario = horario;
        this.servicios = servicios;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getCiudad() {
        return ciudad;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public BigDecimal getLatitud() {
        return latitud;
    }

    public BigDecimal getLongitud() {
        return longitud;
    }

    public String getHorario() {
        return horario;
    }

    public String getServicios() {
        return servicios;
    }
}
