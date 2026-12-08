package ec.edu.monster.vista;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlType;
import java.util.List;

/**
 * Una alternativa de ruta: distancia (m), duración (s), la línea a dibujar y los pasos.
 *
 * @author carlo
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "alternativa", propOrder = {"distanciaMetros", "duracionSegundos", "puntos", "pasos"})
public class AlternativaDto {

    public double distanciaMetros;
    public double duracionSegundos;
    @XmlElementWrapper(name = "puntos")
    @XmlElement(name = "punto")
    public List<PuntoDto> puntos;
    @XmlElementWrapper(name = "pasos")
    @XmlElement(name = "paso")
    public List<PasoDto> pasos;
}
