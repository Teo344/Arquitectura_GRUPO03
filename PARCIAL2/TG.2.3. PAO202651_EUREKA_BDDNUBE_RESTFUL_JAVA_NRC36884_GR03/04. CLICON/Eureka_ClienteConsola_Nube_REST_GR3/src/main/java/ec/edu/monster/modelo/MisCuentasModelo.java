package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** Cuentas del cliente y total por moneda de las activas (RF-08). */
public record MisCuentasModelo(List<CuentaModelo> cuentas, Map<String, BigDecimal> totales) {
}
