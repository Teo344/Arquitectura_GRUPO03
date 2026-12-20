package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Localidad. Del catálogo: codigo, codEstadio, capacidad y precio base (precio). De la FIFA
 * para un partido: codigoPartido, codigoFifa, disponibilidad y precio oficial.
 *
 * @author Antonio Revilla
 */
public class LocalidadModelo {

    private final String codigo;
    private final String codEstadio;
    private final String codigoPartido;
    private final String codigoFifa;
    private final String descripcion;
    private final Integer capacidad;
    private final Integer disponibilidad;
    private final BigDecimal precio;

    public LocalidadModelo(String codigo, String codEstadio, String codigoPartido, String codigoFifa,
            String descripcion, Integer capacidad, Integer disponibilidad, BigDecimal precio) {
        this.codigo = codigo;
        this.codEstadio = codEstadio;
        this.codigoPartido = codigoPartido;
        this.codigoFifa = codigoFifa;
        this.descripcion = descripcion;
        this.capacidad = capacidad;
        this.disponibilidad = disponibilidad;
        this.precio = precio;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getCodEstadio() {
        return codEstadio;
    }

    public String getCodigoPartido() {
        return codigoPartido;
    }

    public String getCodigoFifa() {
        return codigoFifa;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Integer getCapacidad() {
        return capacidad;
    }

    public Integer getDisponibilidad() {
        return disponibilidad;
    }

    public BigDecimal getPrecio() {
        return precio;
    }
}
