package ec.edu.monster.pruebas;

import ec.edu.monster.servicios.CalculadoraFactura;
import ec.edu.monster.servicios.CalculadoraFactura.Totales;
import java.math.BigDecimal;

/**
 * Comprueba descuento por efectivo e IVA, sin base de datos ni servidor:
 * java -cp target/classes ec.edu.monster.pruebas.PruebaCalculoFactura
 *
 * @author Mateo Criollo
 */
public class PruebaCalculoFactura {

    private static final BigDecimal DESCUENTO = new BigDecimal("12");
    private static final BigDecimal IVA = new BigDecimal("15");

    public static void main(String[] args) {
        // 2 palcos (450) + 1 general (100) = 1000
        Totales efectivo = CalculadoraFactura.totales(new BigDecimal("1000"), "EFECTIVO", DESCUENTO, IVA);
        comprobar("descuento efectivo", "120.00", efectivo.descuento());
        comprobar("IVA efectivo", "132.00", efectivo.iva());
        comprobar("total efectivo", "1012.00", efectivo.total());

        Totales credito = CalculadoraFactura.totales(new BigDecimal("1000"), "CREDITO", DESCUENTO, IVA);
        comprobar("descuento crédito", "0.00", credito.descuento());
        comprobar("IVA crédito", "150.00", credito.iva());
        comprobar("total crédito", "1150.00", credito.total());

        // Redondeo: 99.99 * 12 % = 11.9988 -> 12.00; 87.99 * 15 % = 13.1985 -> 13.20
        Totales redondeo = CalculadoraFactura.totales(new BigDecimal("99.99"), "EFECTIVO", DESCUENTO, IVA);
        comprobar("descuento 99.99", "12.00", redondeo.descuento());
        comprobar("IVA 99.99", "13.20", redondeo.iva());
        comprobar("total = subtotal - descuento + IVA", redondeo.subtotal().subtract(redondeo.descuento())
                .add(redondeo.iva()).toPlainString(), redondeo.total());
        System.out.println("OK: descuento del 12 % en efectivo e IVA del 15 % correctos");
    }

    private static void comprobar(String que, String esperado, BigDecimal obtenido) {
        if (new BigDecimal(esperado).compareTo(obtenido) != 0) {
            throw new AssertionError(que + ": se esperaba " + esperado + " y salió " + obtenido);
        }
    }
}
