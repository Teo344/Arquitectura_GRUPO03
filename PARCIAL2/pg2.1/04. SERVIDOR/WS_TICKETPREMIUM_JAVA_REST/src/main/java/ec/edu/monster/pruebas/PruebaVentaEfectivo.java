package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.ClienteRestPrueba.asiento;
import static ec.edu.monster.pruebas.ClienteRestPrueba.cedulaNueva;
import static ec.edu.monster.pruebas.ClienteRestPrueba.delete;
import static ec.edu.monster.pruebas.ClienteRestPrueba.disponibilidad;
import static ec.edu.monster.pruebas.ClienteRestPrueba.esMio;
import static ec.edu.monster.pruebas.ClienteRestPrueba.get;
import static ec.edu.monster.pruebas.ClienteRestPrueba.libres;
import static ec.edu.monster.pruebas.ClienteRestPrueba.login;
import static ec.edu.monster.pruebas.ClienteRestPrueba.numero;
import static ec.edu.monster.pruebas.ClienteRestPrueba.objetos;
import static ec.edu.monster.pruebas.ClienteRestPrueba.ocupante;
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
 * Prueba de una venta en efectivo de dos partidos: carrito, 12 % de descuento, IVA, ocupantes,
 * asientos vendidos, disponibilidad en la Federación y factura en otra moneda. Necesita los tres
 * servidores desplegados.
 *
 * @author carlo
 */
public class PruebaVentaEfectivo {

    public static void main(String[] args) {
        System.out.println("=== PruebaVentaEfectivo ===");
        ClienteRestPrueba prueba = new ClienteRestPrueba();
        String juan = login("1712345678", "cliente123");
        delete("carrito", juan);

        String a1 = libres(juan, "PAR-020", 3, 1).get(0);
        String a2 = libres(juan, "PAR-030", 4, 1).get(0);
        int disp1 = disponibilidad(juan, "PAR-020", 3);
        int disp2 = disponibilidad(juan, "PAR-030", 4);
        BigDecimal subtotal = precio(juan, "PAR-020", 3).add(precio(juan, "PAR-030", 4));

        Respuesta r = reservar(juan, a1);
        prueba.comprobar("reservar " + a1 + " lo pone en el carrito", r.ok() && r.datos().get("cantidad").getAsInt() == 1);
        r = reservar(juan, a2);
        prueba.comprobar("el carrito tiene 2 asientos de 2 partidos y suma " + subtotal,
                r.datos().get("cantidad").getAsInt() == 2 && vale(r.datos(), "subtotal", subtotal));
        prueba.comprobar("el asiento reservado aparece como mío en el mapa", esMio(juan, "PAR-020", a1));

        BigDecimal descuento = redondear(subtotal.multiply(new BigDecimal("0.12")));
        BigDecimal iva = redondear(subtotal.subtract(descuento).multiply(new BigDecimal("0.15")));
        BigDecimal total = subtotal.subtract(descuento).add(iva);
        r = post("facturas/simulacion", juan, "{\"formaPago\":\"EFECTIVO\"}");
        prueba.comprobar("la simulación en efectivo da total " + total, r.ok() && vale(r.datos().getAsJsonObject("totales"), "total", total));

        String primero = cedulaNueva();
        String segundo = cedulaNueva();
        r = post("facturas", juan, "{\"formaPago\":\"EFECTIVO\",\"ocupantes\":[" + ocupante(a1, primero) + "," + ocupante(a2, segundo) + "]}");
        JsonObject factura = r.datos();
        String numero = texto(factura, "numero");
        prueba.comprobar("la factura " + numero + " queda PAGADA", r.ok() && texto(factura, "estado").equals("PAGADA"));
        prueba.comprobar("subtotal " + subtotal + ", descuento 12 % " + descuento + ", IVA " + iva + ", total " + total,
                vale(factura, "subtotal", subtotal) && vale(factura, "descuento", descuento) && vale(factura, "iva", iva) && vale(factura, "total", total));
        List<JsonObject> detalles = objetos(factura.get("detalles")).toList();
        prueba.comprobar("el detalle tiene los 2 asientos con el precio de la Federación", detalles.size() == 2
                && detalles.stream().map(d -> numero(d, "precioUnitario")).reduce(BigDecimal.ZERO, BigDecimal::add).compareTo(subtotal) == 0);
        prueba.comprobar("cada asiento tiene el ocupante indicado",
                detalles.stream().anyMatch(d -> texto(d, "asiento").equals(a1) && texto(d, "ocupanteCedula").equals(primero))
                && detalles.stream().anyMatch(d -> texto(d, "asiento").equals(a2) && texto(d, "ocupanteCedula").equals(segundo)));

        prueba.comprobar("los asientos quedan VENDIDOS", texto(asiento(juan, "PAR-020", a1), "estado").equals("VENDIDO")
                && texto(asiento(juan, "PAR-030", a2), "estado").equals("VENDIDO"));
        prueba.comprobar("la Federación bajó 1 en cada localidad",
                disponibilidad(juan, "PAR-020", 3) == disp1 - 1 && disponibilidad(juan, "PAR-030", 4) == disp2 - 1);
        prueba.comprobar("el carrito queda vacío", get("carrito", juan).datos().get("cantidad").getAsInt() == 0);
        prueba.comprobar("la factura aparece en mis compras", objetos(get("facturas", juan).lista()).anyMatch(f -> texto(f, "numero").equals(numero)));

        r = get("facturas/" + numero + "?moneda=EUR", juan);
        if (r.ok()) {
            JsonObject conversion = r.datos().getAsJsonObject("conversion");
            BigDecimal tasa = numero(conversion, "tasa");
            prueba.comprobar("la factura convertida a EUR usa la tasa de Frankfurter (" + tasa + ")", texto(conversion, "moneda").equals("EUR")
                    && vale(conversion.getAsJsonObject("totales"), "total", redondear(total.multiply(tasa))));
        } else {
            prueba.comprobar("la factura convertida a EUR (Frankfurter respondió " + r.codigo() + ")", false);
        }

        prueba.comprobar("un asiento vendido no se puede reservar (409 ASI-002)", reservar(juan, a1).es(409, "ASI-002"));
        prueba.comprobar("comprar con el carrito vacío responde 400 CAR-001",
                post("facturas", juan, "{\"formaPago\":\"EFECTIVO\"}").es(400, "CAR-001"));
        prueba.comprobar("una forma de pago desconocida responde 400 FAC-002",
                post("facturas", juan, "{\"formaPago\":\"TARJETA\"}").es(400, "FAC-002"));
        prueba.terminar();
    }
}
