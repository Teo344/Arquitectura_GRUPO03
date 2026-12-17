package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.ClienteRestPrueba.asiento;
import static ec.edu.monster.pruebas.ClienteRestPrueba.delete;
import static ec.edu.monster.pruebas.ClienteRestPrueba.get;
import static ec.edu.monster.pruebas.ClienteRestPrueba.libres;
import static ec.edu.monster.pruebas.ClienteRestPrueba.login;
import static ec.edu.monster.pruebas.ClienteRestPrueba.numero;
import static ec.edu.monster.pruebas.ClienteRestPrueba.objetos;
import static ec.edu.monster.pruebas.ClienteRestPrueba.ocupantes;
import static ec.edu.monster.pruebas.ClienteRestPrueba.post;
import static ec.edu.monster.pruebas.ClienteRestPrueba.precio;
import static ec.edu.monster.pruebas.ClienteRestPrueba.reservar;
import static ec.edu.monster.pruebas.ClienteRestPrueba.texto;
import static ec.edu.monster.pruebas.ClienteRestPrueba.vale;

import com.google.gson.JsonObject;
import ec.edu.monster.pruebas.ClienteRestPrueba.Respuesta;
import java.math.BigDecimal;
import java.util.List;

/**
 * Prueba del reporte de ventas: el ADMIN vende 3 asientos a un cliente y el reporte cambia exactamente
 * en esa cantidad y recaudación. También comprueba qué ve cada rol en el mapa. Necesita los servidores
 * desplegados.
 *
 * @author carlo
 */
public class PruebaReporte {

    private static final String PARTIDO = "PAR-024";

    public static void main(String[] args) {
        System.out.println("=== PruebaReporte ===");
        ClienteRestPrueba prueba = new ClienteRestPrueba();
        String admin = login("1712345675", "Monster9");
        delete("carrito", admin);
        JsonObject antes = reporte(admin);

        String general = libres(admin, PARTIDO, 4, 1).get(0);
        BigDecimal porTribuna = precio(admin, PARTIDO, 3).multiply(BigDecimal.TWO);
        BigDecimal porGeneral = precio(admin, PARTIDO, 4);
        List<String> tribuna = libres(admin, PARTIDO, 3, 2);
        tribuna.forEach(a -> reservar(admin, a));
        reservar(admin, general);
        Respuesta r = post("facturas", admin, "{\"formaPago\":\"EFECTIVO\",\"clienteCedula\":\"1712345678\","
                + ocupantes(List.of(tribuna.get(0), tribuna.get(1), general)) + "}");
        String numero = texto(r.datos(), "numero");
        prueba.comprobar("el ADMIN factura a Juan Perez (" + numero + ")", r.ok() && texto(r.datos(), "clienteCedula").equals("1712345678")
                && texto(r.datos(), "vendedorCedula").equals("1712345675"));

        JsonObject despues = reporte(admin);
        BigDecimal recaudado = porTribuna.add(porGeneral);
        prueba.comprobar("el total de asientos del partido es 230", despues.get("totalAsientos").getAsInt() == 230);
        prueba.comprobar("vendidos +3 en el partido", despues.get("totalVendidos").getAsInt() == antes.get("totalVendidos").getAsInt() + 3);
        prueba.comprobar("recaudado +" + recaudado + " (precios antes de descuento e IVA)",
                vale(despues, "totalRecaudado", numero(antes, "totalRecaudado").add(recaudado)));
        prueba.comprobar("Tribuna Lateral: +2 vendidos y +" + porTribuna, cambio(antes, despues, 3, 2, porTribuna));
        prueba.comprobar("General Cabecera Norte: +1 vendido y +" + porGeneral, cambio(antes, despues, 4, 1, porGeneral));
        prueba.comprobar("la suma por localidad cuadra con el total", vale(despues, "totalRecaudado",
                objetos(despues.get("localidades")).map(l -> numero(l, "recaudado")).reduce(BigDecimal.ZERO, BigDecimal::add)));

        JsonObject vendido = asiento(admin, PARTIDO, general);
        prueba.comprobar("el mapa del ADMIN muestra la factura, el cliente y el ocupante del asiento vendido",
                texto(vendido, "factura").equals(numero) && texto(vendido, "cliente").equals("Juan Perez")
                && texto(vendido, "ocupanteNombre").equals("Ocupante de Prueba"));
        String juan = login("1712345678", "cliente123");
        JsonObject vistaCliente = asiento(juan, PARTIDO, general);
        prueba.comprobar("el mapa de un CLIENTE no muestra datos de la venta", !vistaCliente.has("factura") && !vistaCliente.has("cliente"));
        prueba.comprobar("Juan ve la factura en sus compras", objetos(get("facturas", juan).lista()).anyMatch(f -> texto(f, "numero").equals(numero)));
        prueba.comprobar("el reporte de un partido que no existe responde 404 PAR-001", get("reportes/ventas/PAR-999", admin).es(404, "PAR-001"));
        prueba.terminar();
    }

    private static JsonObject reporte(String token) {
        return get("reportes/ventas/" + PARTIDO, token).datos();
    }

    private static boolean cambio(JsonObject antes, JsonObject despues, int localidad, int vendidos, BigDecimal recaudado) {
        JsonObject a = fila(antes, localidad);
        JsonObject d = fila(despues, localidad);
        return d.get("vendidos").getAsInt() == a.get("vendidos").getAsInt() + vendidos
                && vale(d, "recaudado", numero(a, "recaudado").add(recaudado));
    }

    private static JsonObject fila(JsonObject reporte, int localidad) {
        return objetos(reporte.get("localidades")).filter(l -> texto(l, "localidad").endsWith("-" + localidad)).findFirst().orElseThrow();
    }
}
