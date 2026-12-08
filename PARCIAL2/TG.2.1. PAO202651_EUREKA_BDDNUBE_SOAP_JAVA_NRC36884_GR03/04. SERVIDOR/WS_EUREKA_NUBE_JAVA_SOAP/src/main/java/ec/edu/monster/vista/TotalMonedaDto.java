package ec.edu.monster.vista;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;
import java.math.BigDecimal;

/**
 * Total de saldos de las cuentas activas en una moneda ISO (RF-08).
 *
 * @author carlo
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "totalMoneda", propOrder = {"moneda", "total"})
public class TotalMonedaDto {

    public String moneda;
    public BigDecimal total;
}
