package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Datos que necesitan las reglas de crédito, calculados en la base con SYSDATETIME().
 *
 * @author carlo
 */
public record DatosReglas(boolean depositoUltimoMes, int edad, boolean creditoActivo, BigDecimal promedioDepositos,
        BigDecimal promedioRetiros) {
}
