package ec.edu.monster.servicios;

import ec.edu.monster.modelo.Cuota;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Tabla de amortización de cuota fija (sistema francés), pago mensual.
 *
 * <pre>
 * Cuota = Monto / ((1 - (1 + i)^-n) / i),   i = tasaAnual / 12
 * </pre>
 *
 * Cada mes: interés = saldo * i, capital = cuota - interés. La última cuota
 * paga todo el saldo restante, así el saldo final es exactamente 0.00 aunque
 * el redondeo de las cuotas anteriores deje un centavo.
 *
 * @author Mateo Criollo
 */
public final class CalculadoraAmortizacion {

    private static final MathContext PRECISION = MathContext.DECIMAL128;
    private static final BigDecimal DOCE_MESES_POR_CIEN = new BigDecimal("1200");

    private CalculadoraAmortizacion() {
    }

    public static BigDecimal tasaMensual(BigDecimal tasaAnualPorcentaje) {
        return tasaAnualPorcentaje.divide(DOCE_MESES_POR_CIEN, PRECISION);
    }

    public static BigDecimal cuota(BigDecimal monto, int plazo, BigDecimal tasaAnualPorcentaje) {
        BigDecimal i = tasaMensual(tasaAnualPorcentaje);
        BigDecimal factor = BigDecimal.ONE.subtract(BigDecimal.ONE.divide(BigDecimal.ONE.add(i).pow(plazo), PRECISION));
        return monto.multiply(i).divide(factor, PRECISION).setScale(2, RoundingMode.HALF_UP);
    }

    public static List<Cuota> tabla(BigDecimal monto, int plazo, BigDecimal tasaAnualPorcentaje, LocalDate inicio) {
        BigDecimal i = tasaMensual(tasaAnualPorcentaje);
        BigDecimal cuota = cuota(monto, plazo, tasaAnualPorcentaje);
        BigDecimal saldo = monto.setScale(2, RoundingMode.HALF_UP);
        List<Cuota> cuotas = new ArrayList<>(plazo);
        for (int n = 1; n <= plazo; n++) {
            BigDecimal interes = saldo.multiply(i).setScale(2, RoundingMode.HALF_UP);
            BigDecimal capital = n == plazo ? saldo : cuota.subtract(interes);
            saldo = saldo.subtract(capital);
            cuotas.add(new Cuota(n, interes.add(capital), interes, capital, saldo, inicio.plusMonths(n)));
        }
        return cuotas;
    }
}
