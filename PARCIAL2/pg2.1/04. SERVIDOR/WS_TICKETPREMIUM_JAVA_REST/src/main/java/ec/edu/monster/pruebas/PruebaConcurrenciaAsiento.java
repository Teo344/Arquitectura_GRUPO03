package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.ClienteRestPrueba.asiento;
import static ec.edu.monster.pruebas.ClienteRestPrueba.delete;
import static ec.edu.monster.pruebas.ClienteRestPrueba.disponibilidad;
import static ec.edu.monster.pruebas.ClienteRestPrueba.get;
import static ec.edu.monster.pruebas.ClienteRestPrueba.libres;
import static ec.edu.monster.pruebas.ClienteRestPrueba.login;
import static ec.edu.monster.pruebas.ClienteRestPrueba.ocupantes;
import static ec.edu.monster.pruebas.ClienteRestPrueba.post;
import static ec.edu.monster.pruebas.ClienteRestPrueba.reservar;
import static ec.edu.monster.pruebas.ClienteRestPrueba.simultaneas;
import static ec.edu.monster.pruebas.ClienteRestPrueba.texto;

import ec.edu.monster.pruebas.ClienteRestPrueba.Respuesta;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/**
 * Prueba de concurrencia: varios clientes piden el mismo asiento a la vez y solo uno lo obtiene, y dos
 * compras simultáneas del mismo carrito dan una sola factura. También comprueba que 20 consultas
 * simultáneas, que a su vez llaman a la Federación, no agotan los hilos HTTP de Payara. Necesita los
 * servidores desplegados.
 *
 * @author carlo
 */
public class PruebaConcurrenciaAsiento {

    private static final String PARTIDO = "PAR-023";

    private record Reserva(String token, Respuesta respuesta) {
    }

    public static void main(String[] args) {
        System.out.println("=== PruebaConcurrenciaAsiento ===");
        ClienteRestPrueba prueba = new ClienteRestPrueba();
        List<String> tokens = List.of("1712345678", "1712345679", "1709876542", "1712345683", "1712345691").stream()
                .map(cedula -> login(cedula, "cliente123")).toList();
        tokens.forEach(t -> delete("carrito", t));

        String asiento = libres(tokens.get(0), PARTIDO, 5, 1).get(0);
        List<Supplier<Reserva>> pedidos = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            String token = tokens.get(i % tokens.size());
            pedidos.add(() -> new Reserva(token, reservar(token, asiento)));
        }
        List<Reserva> reservas = simultaneas(pedidos);
        List<String> ganadores = reservas.stream().filter(r -> r.respuesta().ok()).map(Reserva::token).distinct().toList();
        prueba.comprobar("10 reservas simultáneas de " + asiento + ": un solo cliente lo obtiene", ganadores.size() == 1);
        List<Respuesta> rechazadas = reservas.stream().map(Reserva::respuesta).filter(r -> !r.ok()).toList();
        prueba.comprobar("las demás responden 409 ASI-002",
                rechazadas.size() >= 8 && rechazadas.stream().allMatch(r -> r.es(409, "ASI-002")));
        prueba.comprobar("el asiento está en un solo carrito",
                tokens.stream().mapToInt(t -> get("carrito", t).datos().get("cantidad").getAsInt()).sum() == 1);

        String ganador = ganadores.get(0);
        int disponibles = disponibilidad(ganador, PARTIDO, 5);
        Supplier<Respuesta> compra = () -> post("facturas", ganador, "{\"formaPago\":\"EFECTIVO\"," + ocupantes(List.of(asiento)) + "}");
        List<Respuesta> compras = simultaneas(List.of(compra, compra));
        prueba.comprobar("dos compras simultáneas del mismo carrito: una factura y un rechazo (CAR-001 o CAR-003)",
                compras.stream().filter(Respuesta::ok).count() == 1
                && compras.stream().filter(r -> !r.ok()).allMatch(r -> List.of("CAR-001", "CAR-003").contains(r.codigo())));
        prueba.comprobar("la Federación bajó exactamente 1", disponibilidad(ganador, PARTIDO, 5) == disponibles - 1);
        prueba.comprobar("el asiento queda VENDIDO", texto(asiento(ganador, PARTIDO, asiento), "estado").equals("VENDIDO"));

        maximoDelCarrito(prueba);

        Supplier<Respuesta> consulta = () -> get("catalogo/partidos/" + PARTIDO, ganador);
        prueba.comprobar("20 consultas simultáneas reciben el precio de la Federación (sin aviso)",
                simultaneas(Collections.nCopies(20, consulta)).stream().allMatch(r -> r.ok() && !r.datos().has("aviso")));
        prueba.terminar();
    }

    /** El mismo cliente con dos sesiones (web y móvil) pide 24 asientos a la vez: solo entran 20. */
    private static void maximoDelCarrito(ClienteRestPrueba prueba) {
        List<String> sesiones = List.of(login("1712345683", "cliente123"), login("1712345683", "cliente123"));
        delete("carrito", sesiones.get(0));
        List<String> asientos = libres(sesiones.get(0), PARTIDO, 4, 24);
        List<Supplier<Respuesta>> pedidos = new ArrayList<>();
        for (int i = 0; i < asientos.size(); i++) {
            String token = sesiones.get(i % 2);
            String codigo = asientos.get(i);
            pedidos.add(() -> reservar(token, codigo));
        }
        List<Respuesta> respuestas = simultaneas(pedidos);
        prueba.comprobar("24 reservas simultáneas desde dos sesiones: entran 20 y las demás responden 409 CAR-002",
                respuestas.stream().filter(Respuesta::ok).count() == 20
                && respuestas.stream().filter(r -> !r.ok()).allMatch(r -> r.es(409, "CAR-002"))
                && get("carrito", sesiones.get(0)).datos().get("cantidad").getAsInt() == 20);
        delete("carrito", sesiones.get(0));
    }
}
