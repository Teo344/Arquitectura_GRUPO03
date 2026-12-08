package ec.edu.monster.vista;

import jakarta.json.bind.annotation.JsonbPropertyOrder;
import java.math.BigDecimal;

/**
 * Total de saldos de las cuentas activas en una moneda ISO (RF-08).
 *
 * @author carlo
 */
@JsonbPropertyOrder({"moneda", "total"})
public class TotalMonedaDto {

    public String moneda;
    public BigDecimal total;
}
