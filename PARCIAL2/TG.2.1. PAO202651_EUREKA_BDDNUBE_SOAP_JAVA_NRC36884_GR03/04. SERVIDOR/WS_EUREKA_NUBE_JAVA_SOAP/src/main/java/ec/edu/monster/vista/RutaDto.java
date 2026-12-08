package ec.edu.monster.vista;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlType;
import java.math.BigDecimal;
import java.util.List;

/**
 * Rutas hasta una agencia (RF-12). indiceMasRapida / indiceMasCorta: posición (desde 0) en alternativas.
 *
 * @author carlo
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ruta", propOrder = {"agencia", "latitudOrigen", "longitudOrigen", "proveedor", "indiceMasRapida", "indiceMasCorta", "alternativas"})
public class RutaDto {

    public AgenciaDto agencia;
    public BigDecimal latitudOrigen;
    public BigDecimal longitudOrigen;
    public String proveedor;
    public int indiceMasRapida;
    public int indiceMasCorta;
    @XmlElementWrapper(name = "alternativas")
    @XmlElement(name = "alternativa")
    public List<AlternativaDto> alternativas;
}
