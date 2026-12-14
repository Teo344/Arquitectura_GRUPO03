package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Detalle del cálculo del monto máximo: ((promDep - promRet) * 30%) * 6.
 *
 * @author Mateo Criollo
 */
public record MontoMaximo(String cedula, BigDecimal promedioDepositos, BigDecimal promedioRetiros,
        BigDecimal montoMaximo) {
}
