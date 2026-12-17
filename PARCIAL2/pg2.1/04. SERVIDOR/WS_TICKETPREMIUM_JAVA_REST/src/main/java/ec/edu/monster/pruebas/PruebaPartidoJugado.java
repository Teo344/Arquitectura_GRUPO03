package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.ClienteRestPrueba.delete;
import static ec.edu.monster.pruebas.ClienteRestPrueba.disponibilidad;
import static ec.edu.monster.pruebas.ClienteRestPrueba.enviar;
import static ec.edu.monster.pruebas.ClienteRestPrueba.esMio;
import static ec.edu.monster.pruebas.ClienteRestPrueba.libres;
import static ec.edu.monster.pruebas.ClienteRestPrueba.login;
import static ec.edu.monster.pruebas.ClienteRestPrueba.ocupantes;
import static ec.edu.monster.pruebas.ClienteRestPrueba.post;
import static ec.edu.monster.pruebas.ClienteRestPrueba.reservar;

import ec.edu.monster.pruebas.ClienteRestPrueba.Respuesta;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Prueba de que no se vende un partido que ya empezó (PAR-002): el ADMIN crea un partido, un cliente
 * reserva y el partido pasa a una fecha anterior. Borra lo que crea. Necesita TicketPremium y la
 * Federación desplegados.
 *
 * @author carlo
 */
public class PruebaPartidoJugado {

    private static final String PARTIDO = "PAR-JUG";
    private static final String EFECTIVO = "{\"formaPago\":\"EFECTIVO\"}";

    public static void main(String[] args) {
        System.out.println("=== PruebaPartidoJugado ===");
        ClienteRestPrueba prueba = new ClienteRestPrueba();
        String admin = login("1712345675", "Monster9");
        String juan = login("1712345678", "cliente123");
        delete("carrito", juan);
        LocalDateTime ahora = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        delete("partidos/" + PARTIDO, admin);
        prueba.comprobar("ADMIN crea un partido para mañana", guardar("POST", "partidos", admin, ahora.plusDays(1)).ok());
        List<String> asientos = libres(juan, PARTIDO, 3, 2);
        String reservado = asientos.get(0);
        prueba.comprobar("antes del partido se puede reservar", reservar(juan, reservado).ok());
        int disponibles = disponibilidad(juan, PARTIDO, 3);

        guardar("PUT", "partidos/" + PARTIDO, admin, ahora.minusMinutes(5));
        Respuesta r = reservar(juan, asientos.get(1));
        prueba.comprobar("si empezó hace 5 minutos, reservar responde 409 PAR-002 con el partido",
                r.es(409, "PAR-002") && r.json().getAsJsonArray("detalles").get(0).getAsString().startsWith("Ecuador vs Perú fue el "));
        prueba.comprobar("simular el carrito con ese partido responde 409 PAR-002", post("facturas/simulacion", juan, EFECTIVO).es(409, "PAR-002"));
        prueba.comprobar("comprar lo ya reservado responde 409 PAR-002",
                post("facturas", juan, "{\"formaPago\":\"EFECTIVO\"," + ocupantes(List.of(reservado)) + "}").es(409, "PAR-002"));
        prueba.comprobar("el asiento sigue en el carrito, la Federación no cambia y se puede quitar", esMio(juan, PARTIDO, reservado)
                && disponibilidad(juan, PARTIDO, 3) == disponibles && delete("carrito/asientos/" + reservado, juan).ok());
        prueba.comprobar("un asiento que no existe sigue respondiendo 404 ASI-001", reservar(juan, "NO-EXISTE").es(404, "ASI-001"));

        guardar("PUT", "partidos/" + PARTIDO, admin, ahora.plusMinutes(30));
        prueba.comprobar("30 minutos antes del partido todavía se puede reservar", reservar(juan, reservado).ok());
        delete("carrito", juan);
        prueba.comprobar("ADMIN elimina el partido de prueba", delete("partidos/" + PARTIDO, admin).ok());
        prueba.terminar();
    }

    private static Respuesta guardar(String metodo, String ruta, String admin, LocalDateTime fechaHora) {
        return enviar(metodo, ruta, admin, "{\"codigo\":\"" + PARTIDO + "\",\"equipoLocal\":\"Ecuador\",\"equipoVisitante\":\"Perú\","
                + "\"fechaHora\":\"" + fechaHora.truncatedTo(ChronoUnit.MINUTES) + "\",\"estadioCodigo\":\"EST-001\"}");
    }
}
