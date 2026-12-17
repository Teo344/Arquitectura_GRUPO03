package ec.edu.monster.servicios;

import ec.edu.monster.modelo.Cuota;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Tabla de amortización de cuota fija y pago mensual (sección "Módulo de Crédito" del PDF):
 * cuota = monto / ((1 - (1 + i)^-n) / i), con i = tasa anual / 12.
 * <p>
 * Cada fila redondea a centavos el interés (saldo × i) y el capital es la cuota menos el interés,
 * como la tabla de ejemplo del PDF (450 a 6 meses: cuota 78.65). La última cuota paga todo el saldo
 * que queda, así el saldo termina en 0.00 aunque el redondeo deje un centavo.
 *
 * @author carlo
 */
public final class CalculadoraAmortizacion {

    private static final MathContext PRECISION = MathContext.DECIMAL128;

    private CalculadoraAmortizacion() {
    }

    public static BigDecimal cuota(BigDecimal monto, int plazo, BigDecimal tasaAnual) {
        BigDecimal i = tasaMensual(tasaAnual);
        BigDecimal factor = BigDecimal.ONE.add(i).pow(plazo, PRECISION);
        BigDecimal descuento = BigDecimal.ONE.subtract(BigDecimal.ONE.divide(factor, PRECISION));
        return redondear(monto.multiply(i).divide(descuento, PRECISION));
    }

    public static List<Cuota> tabla(BigDecimal monto, int plazo, BigDecimal tasaAnual, LocalDate inicio) {
        BigDecimal i = tasaMensual(tasaAnual);
        BigDecimal cuota = cuota(monto, plazo, tasaAnual);
        BigDecimal saldo = redondear(monto);
        List<Cuota> tabla = new ArrayList<>(plazo);
        for (int k = 1; k <= plazo; k++) {
            BigDecimal interes = redondear(saldo.multiply(i));
            BigDecimal capital = k == plazo ? saldo : cuota.subtract(interes);
            saldo = saldo.subtract(capital);
            tabla.add(new Cuota(k, capital.add(interes), interes, capital, saldo, inicio.plusMonths(k)));
        }
        return tabla;
    }

    /** A centavos, con el medio centavo hacia arriba. */
    public static BigDecimal redondear(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }

    private static BigDecimal tasaMensual(BigDecimal tasaAnual) {
        return tasaAnual.divide(BigDecimal.valueOf(1200), PRECISION);
    }
}
