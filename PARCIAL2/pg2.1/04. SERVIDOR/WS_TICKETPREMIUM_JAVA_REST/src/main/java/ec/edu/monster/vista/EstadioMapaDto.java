package ec.edu.monster.vista;

import java.math.BigDecimal;

/**
 * Estadio con su ubicación.
 *
 * @author carlo
 */
public class EstadioMapaDto {

    public String codigo;
    public String nombre;
    public String ciudad;
    public int capacidadTotal;
    public String paisCodigo;
    public String pais;
    public BigDecimal latitud;
    public BigDecimal longitud;
    public PuntoPartidaDto puntoPartida;
}
