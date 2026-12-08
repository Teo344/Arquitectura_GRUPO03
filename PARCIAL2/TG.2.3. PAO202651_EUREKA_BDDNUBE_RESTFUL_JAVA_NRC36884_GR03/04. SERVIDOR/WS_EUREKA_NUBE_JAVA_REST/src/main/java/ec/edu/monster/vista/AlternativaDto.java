package ec.edu.monster.vista;

import jakarta.json.bind.annotation.JsonbPropertyOrder;
import java.util.List;

/**
 * Una alternativa de ruta: distancia (m), duración (s), la línea a dibujar y los pasos.
 *
 * @author carlo
 */
@JsonbPropertyOrder({"distanciaMetros", "duracionSegundos", "puntos", "pasos"})
public class AlternativaDto {

    public double distanciaMetros;
    public double duracionSegundos;
    public List<PuntoDto> puntos;
    public List<PasoDto> pasos;
}
