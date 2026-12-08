package ec.edu.monster.vista;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlType;
import java.math.BigDecimal;
import java.util.List;

/**
 * Cobros recibidos (RF-19): totales (pagos COMPLETADOS) y detalle, el más reciente primero.
 *
 * @author carlo
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "resumenCobros", propOrder = {"cantidad", "total", "establecimientos", "pagos"})
public class ResumenCobrosDto {

    public int cantidad;
    public BigDecimal total;
    @XmlElementWrapper(name = "establecimientos")
    @XmlElement(name = "establecimiento")
    public List<EstablecimientoDto> establecimientos;
    @XmlElementWrapper(name = "pagos")
    @XmlElement(name = "pago")
    public List<PagoDto> pagos;
}
