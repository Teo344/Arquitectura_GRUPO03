package ec.edu.monster.vista;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

/**
 * Instrucción de la ruta en español y su distancia en metros.
 *
 * @author carlo
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "paso", propOrder = {"instruccion", "distanciaMetros"})
public class PasoDto {

    public String instruccion;
    public double distanciaMetros;
}
