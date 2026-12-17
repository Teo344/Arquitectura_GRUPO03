package ec.edu.monster.pruebas;

import ec.edu.monster.modelo.Factura;
import ec.edu.monster.modelo.Totales;
import ec.edu.monster.servicios.CalculadoraFactura;
import java.math.BigDecimal;

/**
 * Prueba de los totales de la factura sin servidor ni base, con el ejemplo del PDF.
 *
 * @author carlo
 */
public class PruebaFacturacion {

    public static void main(String[] args) {
        System.out.println("=== PruebaFacturacion ===");
        ClienteRestPrueba prueba = new ClienteRestPrueba();
        prueba.comprobar("efectivo 200.00: descuento 24.00, IVA 26.40, total 202.40 (ejemplo del PDF)",
                totales("200", Factura.EFECTIVO, "24.00", "26.40", "202.40"));
        prueba.comprobar("crédito 200.00: sin descuento, IVA 30.00, total 230.00", totales("200", Factura.CREDITO, "0", "30", "230"));
        prueba.comprobar("QR 200.00: sin descuento, total 230.00", totales("200", Factura.QR, "0", "30", "230"));
        prueba.comprobar("efectivo 333.33: descuento 40.00, IVA 44.00, total 337.33",
                totales("333.33", Factura.EFECTIVO, "40.00", "44.00", "337.33"));
        prueba.comprobar("efectivo 800.00 (palco + tribuna + general): total 809.60",
                totales("800", Factura.EFECTIVO, "96.00", "105.60", "809.60"));
        prueba.terminar();
    }

    private static boolean totales(String subtotal, String forma, String descuento, String iva, String total) {
        Totales t = CalculadoraFactura.calcular(new BigDecimal(subtotal), forma, BigDecimal.valueOf(15), BigDecimal.valueOf(12));
        return igual(t.descuento(), descuento) && igual(t.iva(), iva) && igual(t.total(), total)
                && t.total().compareTo(t.subtotal().subtract(t.descuento()).add(t.iva())) == 0;
    }

    private static boolean igual(BigDecimal valor, String esperado) {
        return valor.compareTo(new BigDecimal(esperado)) == 0;
    }
}
