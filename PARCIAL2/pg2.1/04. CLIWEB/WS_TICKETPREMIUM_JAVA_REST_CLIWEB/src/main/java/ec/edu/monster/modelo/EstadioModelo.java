package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Estadio del catálogo, con el nombre de su país, su ubicación y su punto de partida conocido (mapa).
 *
 * @author Antonio Revilla
 */
public class EstadioModelo {

    private final String codigo;
    private final String nombre;
    private final String ciudad;
    private final Integer capacidad;
    private final String codPais;
    private final String pais;
    private final BigDecimal latitud;
    private final BigDecimal longitud;
    private final String puntoPartida;
    private final BigDecimal latitudPartida;
    private final BigDecimal longitudPartida;

    public EstadioModelo(String codigo, String nombre, String ciudad, Integer capacidad, String codPais, String pais,
            BigDecimal latitud, BigDecimal longitud, String puntoPartida, BigDecimal latitudPartida,
            BigDecimal longitudPartida) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.ciudad = ciudad;
        this.capacidad = capacidad;
        this.codPais = codPais;
        this.pais = pais;
        this.latitud = latitud;
        this.longitud = longitud;
        this.puntoPartida = puntoPartida;
        this.latitudPartida = latitudPartida;
        this.longitudPartida = longitudPartida;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCiudad() {
        return ciudad;
    }

    public Integer getCapacidad() {
        return capacidad;
    }

    public String getCodPais() {
        return codPais;
    }

    public String getPais() {
        return pais;
    }

    public BigDecimal getLatitud() {
        return latitud;
    }

    public BigDecimal getLongitud() {
        return longitud;
    }

    public String getPuntoPartida() {
        return puntoPartida;
    }

    public BigDecimal getLatitudPartida() {
        return latitudPartida;
    }

    public BigDecimal getLongitudPartida() {
        return longitudPartida;
    }
}
