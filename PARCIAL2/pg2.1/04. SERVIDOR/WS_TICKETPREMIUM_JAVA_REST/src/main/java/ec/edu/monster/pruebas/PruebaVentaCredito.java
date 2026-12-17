package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.ClienteRestPrueba.asiento;
import static ec.edu.monster.pruebas.ClienteRestPrueba.banco;
import static ec.edu.monster.pruebas.ClienteRestPrueba.delete;
import static ec.edu.monster.pruebas.ClienteRestPrueba.disponibilidad;
import static ec.edu.monster.pruebas.ClienteRestPrueba.esMio;
import static ec.edu.monster.pruebas.ClienteRestPrueba.get;
import static ec.edu.monster.pruebas.ClienteRestPrueba.libres;
import static ec.edu.monster.pruebas.ClienteRestPrueba.login;
import static ec.edu.monster.pruebas.ClienteRestPrueba.numero;
import static ec.edu.monster.pruebas.ClienteRestPrueba.objetos;
import static ec.edu.monster.pruebas.ClienteRestPrueba.ocupantes;
import static ec.edu.monster.pruebas.ClienteRestPrueba.post;
import static ec.edu.monster.pruebas.ClienteRestPrueba.precio;
import static ec.edu.monster.pruebas.ClienteRestPrueba.redondear;
import static ec.edu.monster.pruebas.ClienteRestPrueba.reservar;
import static ec.edu.monster.pruebas.ClienteRestPrueba.texto;
import static ec.edu.monster.pruebas.ClienteRestPrueba.vale;

import com.google.gson.JsonObject;
import ec.edu.monster.pruebas.ClienteRestPrueba.Respuesta;
import java.math.BigDecimal;
import java.util.List;

/**
 * Prueba de una venta a crédito directo: evaluación y simulación del Banco, tabla de amortización en
 * la factura, rechazos (crédito activo, monto máximo, sin depósitos) y su compensación. Necesita los
 * tres servidores desplegados.
 *
 * @author carlo
 */
public class PruebaVentaCredito {

    private static final String ANA = "1712345683";
    private static final String A_12_MESES = "{\"formaPago\":\"CREDITO\",\"plazoMeses\":12}";

    public static void main(String[] args) {
        System.out.println("=== PruebaVentaCredito ===");
        ClienteRestPrueba prueba = new ClienteRestPrueba();
        anularCreditosDePrueba(ANA);

        String ana = login("ana@email.com", "cliente123");
        delete("carrito", ana);
        List<String> asientos = libres(ana, "PAR-021", 3, 2);
        int disponibles = disponibilidad(ana, "PAR-021", 3);
        BigDecimal total = redondear(precio(ana, "PAR-021", 3).multiply(new BigDecimal("2.30")));
        asientos.forEach(a -> reservar(ana, a));

        Respuesta r = post("facturas/simulacion", ana, A_12_MESES);
        JsonObject credito = r.datos().getAsJsonObject("credito");
        prueba.comprobar("la simulación: sujeto de crédito, monto máximo 2700.00 y el total " + total + " alcanza",
                r.ok() && credito.get("sujetoCredito").getAsBoolean() && vale(credito, "montoMaximo", new BigDecimal("2700"))
                && credito.get("alcanza").getAsBoolean() && vale(r.datos().getAsJsonObject("totales"), "descuento", BigDecimal.ZERO));
        prueba.comprobar("la simulación trae la tabla de 12 cuotas del Banco",
                credito.getAsJsonObject("simulacion").getAsJsonArray("cuotas").size() == 12);
        prueba.comprobar("un plazo de 20 meses responde 400 FAC-006",
                post("facturas", ana, "{\"formaPago\":\"CREDITO\",\"plazoMeses\":20}").es(400, "FAC-006"));

        r = post("facturas", ana, credito(12, asientos));
        JsonObject factura = r.datos();
        String numero = texto(factura, "numero");
        prueba.comprobar("la factura " + numero + " a crédito queda PAGADA sin descuento, total " + total, r.ok()
                && texto(factura, "estado").equals("PAGADA") && texto(factura, "formaPago").equals("CREDITO") && vale(factura, "total", total));
        List<JsonObject> cuotas = objetos(factura.getAsJsonObject("credito").get("cuotas")).toList();
        prueba.comprobar("la factura trae la tabla de amortización: 12 cuotas, saldo final 0.00 y el capital suma " + total,
                cuotas.size() == 12 && vale(cuotas.get(11), "saldo", BigDecimal.ZERO)
                && cuotas.stream().map(c -> numero(c, "capitalPagado")).reduce(BigDecimal.ZERO, BigDecimal::add).compareTo(total) == 0);
        r = get("facturas/" + numero + "/amortizacion", ana);
        prueba.comprobar("GET facturas/" + numero + "/amortizacion responde la misma tabla", r.ok() && r.datos().getAsJsonArray("cuotas").size() == 12);
        prueba.comprobar("el crédito aparece ACTIVO en mis créditos con la factura como referencia", objetos(get("creditos", ana).lista())
                .anyMatch(c -> numero.equals(texto(c, "referencia")) && texto(c, "estado").equals("ACTIVO")));
        prueba.comprobar("la Federación bajó 2 y los asientos quedan VENDIDOS", disponibilidad(ana, "PAR-021", 3) == disponibles - 2
                && texto(asiento(ana, "PAR-021", asientos.get(0)), "estado").equals("VENDIDO"));

        // Ana ya tiene un crédito activo: el Banco la rechaza y la venta se compensa
        String otro = libres(ana, "PAR-021", 3, 1).get(0);
        reservar(ana, otro);
        disponibles = disponibilidad(ana, "PAR-021", 3);
        prueba.comprobar("con un crédito activo el Banco responde 409 CRE-001",
                post("facturas", ana, credito(6, List.of(otro))).es(409, "CRE-001"));
        prueba.comprobar("compensación: la Federación reintegró y el asiento sigue en el carrito",
                disponibilidad(ana, "PAR-021", 3) == disponibles && esMio(ana, "PAR-021", otro));
        delete("carrito", ana);

        // María Gómez: su máximo es 360.00 y dos palcos pasan de 1000.00
        String maria = login("1712345679", "cliente123");
        delete("carrito", maria);
        List<String> dosPalcos = libres(maria, "PAR-021", 1, 2);
        dosPalcos.forEach(a -> reservar(maria, a));
        int palcos = disponibilidad(maria, "PAR-021", 1);
        credito = post("facturas/simulacion", maria, "{\"formaPago\":\"CREDITO\"}").datos().getAsJsonObject("credito");
        prueba.comprobar("la simulación avisa que el total no alcanza con el máximo de 360.00",
                !credito.get("alcanza").getAsBoolean() && vale(credito, "montoMaximo", new BigDecimal("360")));
        prueba.comprobar("comprar a crédito por encima del máximo responde 409 CRE-002",
                post("facturas", maria, credito(6, dosPalcos)).es(409, "CRE-002"));
        prueba.comprobar("compensación: la Federación reintegró los 2 palcos", disponibilidad(maria, "PAR-021", 1) == palcos);
        prueba.comprobar("los 2 palcos siguen en su carrito", get("carrito", maria).datos().get("cantidad").getAsInt() == 2);
        delete("carrito", maria);

        // María García no tiene depósitos en el último mes
        String garcia = login("1718765439", "cliente123");
        delete("carrito", garcia);
        List<String> uno = libres(garcia, "PAR-021", 4, 1);
        reservar(garcia, uno.get(0));
        r = post("facturas", garcia, credito(3, uno));
        prueba.comprobar("sin depósitos en el último mes responde 409 CRE-001 con el motivo",
                r.es(409, "CRE-001") && !r.json().getAsJsonArray("detalles").isEmpty());
        delete("carrito", garcia);

        anularCreditosDePrueba(ANA);
        prueba.terminar();
    }

    private static String credito(int plazo, List<String> asientos) {
        return "{\"formaPago\":\"CREDITO\",\"plazoMeses\":" + plazo + "," + ocupantes(asientos) + "}";
    }

    /** Anula en el Banco los créditos ACTIVOS de una venta (referencia FAC-...) para poder repetir la prueba. */
    private static void anularCreditosDePrueba(String cedula) {
        objetos(banco("GET", "api/creditos?cedula=" + cedula).lista())
                .filter(c -> texto(c, "estado").equals("ACTIVO") && c.has("referencia") && texto(c, "referencia").startsWith("FAC-"))
                .forEach(c -> banco("PUT", "api/creditos/" + c.get("codigo").getAsInt() + "/anular"));
    }
}
