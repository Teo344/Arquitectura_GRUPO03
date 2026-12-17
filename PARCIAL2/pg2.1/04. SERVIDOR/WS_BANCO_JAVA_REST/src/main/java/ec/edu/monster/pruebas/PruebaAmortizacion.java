package ec.edu.monster.pruebas;

import ec.edu.monster.modelo.Cuota;
import ec.edu.monster.servicios.CalculadoraAmortizacion;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Prueba de la tabla de amortización sin servidor ni base: el ejemplo del PDF (450 a 6 meses, 16.5 %
 * anual) da cuota 78.65 y las filas 1 a 5 de la tabla del PDF. La fila 6 paga el saldo que queda
 * (78.66) para cerrar en 0.00.
 *
 * @author carlo
 */
public class PruebaAmortizacion {

    private static final BigDecimal TASA = new BigDecimal("16.5");

    public static void main(String[] args) {
        System.out.println("=== PruebaAmortizacion ===");
        ClienteRestPrueba prueba = new ClienteRestPrueba();
        BigDecimal monto = new BigDecimal("450");
        prueba.comprobar("cuota de 450 a 6 meses = 78.65", CalculadoraAmortizacion.cuota(monto, 6, TASA).toString().equals("78.65"));

        List<Cuota> tabla = CalculadoraAmortizacion.tabla(monto, 6, TASA, LocalDate.of(2026, 6, 15));
        String[] pdf = {"78.65 6.19 72.46 377.54", "78.65 5.19 73.46 304.08", "78.65 4.18 74.47 229.61",
            "78.65 3.16 75.49 154.12", "78.65 2.12 76.53 77.59", "78.66 1.07 77.59 0.00"};
        prueba.comprobar("la tabla tiene 6 filas", tabla.size() == 6);
        for (int k = 0; k < 6; k++) {
            Cuota c = tabla.get(k);
            String fila = c.valorCuota() + " " + c.interesPagado() + " " + c.capitalPagado() + " " + c.saldo();
            prueba.comprobar("fila " + (k + 1) + ": " + fila, c.numero() == k + 1 && fila.equals(pdf[k]));
        }
        prueba.comprobar("la primera cuota vence un mes después", tabla.get(0).fechaPago().equals(LocalDate.of(2026, 7, 15)));
        prueba.comprobar("el capital pagado suma el monto", capital(tabla).compareTo(monto) == 0);
        prueba.comprobar("cada cuota = interés + capital",
                tabla.stream().allMatch(c -> c.valorCuota().equals(c.interesPagado().add(c.capitalPagado()))));

        BigDecimal otro = new BigDecimal("2250");
        for (int plazo : new int[]{3, 12, 18}) {
            List<Cuota> otra = CalculadoraAmortizacion.tabla(otro, plazo, TASA, LocalDate.now());
            prueba.comprobar("2250 a " + plazo + " meses cierra en 0.00 y suma el capital", otra.size() == plazo
                    && otra.get(plazo - 1).saldo().signum() == 0 && capital(otra).compareTo(otro) == 0);
        }
        prueba.terminar();
    }

    private static BigDecimal capital(List<Cuota> tabla) {
        return tabla.stream().map(Cuota::capitalPagado).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
