package ec.edu.monster.pruebas;

import ec.edu.monster.modelo.Cuota;
import ec.edu.monster.servicios.CalculadoraAmortizacion;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Comprueba la tabla con el ejemplo del enunciado: 450.00 a 6 cuotas al 16.5%
 * anual da cuota 78.65 y saldo final 0.00 (igual a PAGO de Excel). Sin base de
 * datos ni servidor: java -cp target/classes ec.edu.monster.pruebas.PruebaCalculoAmortizacion
 *
 * @author Mateo Criollo
 */
public class PruebaCalculoAmortizacion {

    public static void main(String[] args) {
        BigDecimal tasa = new BigDecimal("16.50");
        List<Cuota> tabla = CalculadoraAmortizacion.tabla(new BigDecimal("450.00"), 6, tasa, LocalDate.of(2026, 6, 1));
        System.out.println("# Cuota  Valor Cuota  Interés  Capital  Saldo");
        tabla.forEach(c -> System.out.printf("%7d %12s %8s %8s %8s%n",
                c.numero(), c.valorCuota(), c.interes(), c.capital(), c.saldo()));

        comprobar("cuota", "78.65", CalculadoraAmortizacion.cuota(new BigDecimal("450.00"), 6, tasa));
        // Filas 1 y 5 de la tabla de ejemplo del enunciado
        comprobar("interés cuota 1", "6.19", tabla.get(0).interes());
        comprobar("capital cuota 1", "72.46", tabla.get(0).capital());
        comprobar("saldo cuota 1", "377.54", tabla.get(0).saldo());
        comprobar("saldo cuota 5", "77.59", tabla.get(4).saldo());
        comprobar("saldo final", "0.00", tabla.get(5).saldo());
        comprobar("cuota del crédito de carga (600 a 6)", "104.87",
                CalculadoraAmortizacion.cuota(new BigDecimal("600.00"), 6, tasa));
        System.out.println("OK: la tabla coincide con el ejemplo del enunciado");
    }

    private static void comprobar(String que, String esperado, BigDecimal obtenido) {
        if (new BigDecimal(esperado).compareTo(obtenido) != 0) {
            throw new AssertionError(que + ": se esperaba " + esperado + " y salió " + obtenido);
        }
    }
}
