package ec.edu.monster.vista;

import java.util.List;

/**
 * Una ruta en auto hasta el estadio.
 *
 * @author carlo
 */
public class AlternativaRutaDto {

    public double distanciaMetros;
    public double duracionSegundos;
    public List<PuntoRutaDto> puntos;
    public List<PasoRutaDto> pasos;
}
