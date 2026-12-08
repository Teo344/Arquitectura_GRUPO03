package ec.edu.monster.vista;

import jakarta.json.bind.annotation.JsonbPropertyOrder;

/**
 * Instrucción de la ruta en español y su distancia en metros.
 *
 * @author carlo
 */
@JsonbPropertyOrder({"instruccion", "distanciaMetros"})
public class PasoDto {

    public String instruccion;
    public double distanciaMetros;
}
