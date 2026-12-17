package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.ClienteRestPrueba.delete;
import static ec.edu.monster.pruebas.ClienteRestPrueba.disponibilidad;
import static ec.edu.monster.pruebas.ClienteRestPrueba.esMio;
import static ec.edu.monster.pruebas.ClienteRestPrueba.get;
import static ec.edu.monster.pruebas.ClienteRestPrueba.libres;
import static ec.edu.monster.pruebas.ClienteRestPrueba.login;
import static ec.edu.monster.pruebas.ClienteRestPrueba.ocupantes;
import static ec.edu.monster.pruebas.ClienteRestPrueba.post;
import static ec.edu.monster.pruebas.ClienteRestPrueba.reservar;
import static ec.edu.monster.pruebas.ClienteRestPrueba.texto;

import ec.edu.monster.pruebas.ClienteRestPrueba.Respuesta;
import java.util.List;

/**
 * Prueba de la compensación con el Banco detenido: las ventas a crédito y con QR responden 503, la
 * Federación recupera la disponibilidad y los asientos siguen en el carrito; en efectivo la venta se
 * completa. Antes de ejecutarla hay que detener el Banco y después volver a habilitarlo:
 * <pre>
 *   asadmin disable WS_BANCO_JAVA_REST
 *   asadmin enable WS_BANCO_JAVA_REST
 * </pre>
 *
 * @author carlo
 */
public class PruebaCompensacion {

    private static final String PARTIDO = "PAR-025";

    public static void main(String[] args) {
        System.out.println("=== PruebaCompensacion (con el Banco detenido) ===");
        ClienteRestPrueba prueba = new ClienteRestPrueba();
        boolean detenido = ClienteRestPrueba.banco("GET", "").http() != 200;
        prueba.comprobar("WS_BANCO_JAVA_REST está detenido", detenido);
        if (!detenido) {
            System.out.println("Deshabilite WS_BANCO_JAVA_REST y vuelva a ejecutar la prueba.");
            prueba.terminar();
        }

        String pedro = login("1712345691", "cliente123");
        delete("carrito", pedro);
        List<String> asientos = libres(pedro, PARTIDO, 3, 2);
        asientos.forEach(a -> reservar(pedro, a));
        int disponibles = disponibilidad(pedro, PARTIDO, 3);
        int facturas = get("facturas", pedro).lista().size();

        for (String forma : List.of("CREDITO", "QR")) {
            prueba.comprobar(forma + ": responde 503 INT-002 (Banco no disponible)",
                    post("facturas", pedro, "{\"formaPago\":\"" + forma + "\",\"plazoMeses\":6," + ocupantes(asientos) + "}").es(503, "INT-002"));
            prueba.comprobar(forma + ": la Federación reintegró la disponibilidad (" + disponibles + ")",
                    disponibilidad(pedro, PARTIDO, 3) == disponibles);
            prueba.comprobar(forma + ": los 2 asientos siguen reservados en el carrito", asientos.stream().allMatch(a -> esMio(pedro, PARTIDO, a)));
        }
        prueba.comprobar("no se guardó ninguna factura de los intentos fallidos", get("facturas", pedro).lista().size() == facturas);

        Respuesta r = post("facturas", pedro, "{\"formaPago\":\"EFECTIVO\"," + ocupantes(asientos) + "}");
        prueba.comprobar("en efectivo la venta se completa sin el Banco", r.ok() && texto(r.datos(), "estado").equals("PAGADA")
                && disponibilidad(pedro, PARTIDO, 3) == disponibles - 2);
        prueba.terminar();
    }
}
