package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.ClienteRestPrueba.enviar;
import static ec.edu.monster.pruebas.ClienteRestPrueba.get;
import static ec.edu.monster.pruebas.ClienteRestPrueba.post;

import com.google.gson.JsonElement;
import ec.edu.monster.pruebas.ClienteRestPrueba.Respuesta;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * Prueba de la Federación (puntos 3, 4 y 5 del PDF): partidos disponibles, localidades con
 * disponibilidad, decremento con su límite e idempotencia por referencia, reintegro (compensación),
 * decrementos simultáneos, sincronización de un partido y la clave de API. Deja los datos como los
 * encontró. Necesita WS_FIFA_JAVA_REST desplegado.
 *
 * @author carlo
 */
public class PruebaFifa {

    private static final int HILOS = 10;

    public static void main(String[] args) {
        System.out.println("=== PruebaFifa ===");
        ClienteRestPrueba prueba = new ClienteRestPrueba();

        prueba.comprobar("sin X-Clave-Api responde 401 API-001", enviar("GET", "partidos", null, null).es(401, "API-001"));
        prueba.comprobar("con otra clave responde 401 API-001", enviar("GET", "partidos", null, "otra").es(401, "API-001"));

        List<String> fechas = textos(get("partidos").lista(), "fechaHora");
        prueba.comprobar("hay partidos disponibles (" + fechas.size() + ")", !fechas.isEmpty());
        String hoy = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        prueba.comprobar("todos son desde hoy " + hoy, fechas.stream().allMatch(f -> f.compareTo(hoy) >= 0));
        prueba.comprobar("vienen ordenados por fecha", fechas.equals(fechas.stream().sorted().toList()));

        String partido = textos(get("partidos").lista(), "codigo").get(0);
        Respuesta localidades = get("partidos/" + partido + "/localidades");
        prueba.comprobar(partido + " tiene localidades con disponibilidad y precio", !localidades.lista().isEmpty()
                && flujo(localidades.lista()).allMatch(l -> l.getAsJsonObject().get("disponibilidad").getAsInt() > 0
                && l.getAsJsonObject().get("precio").getAsBigDecimal().compareTo(BigDecimal.ZERO) > 0));
        prueba.comprobar("un partido que no existe responde 404 FIFA-001", get("partidos/PAR-999").es(404, "FIFA-001"));

        // Con cupo para los decrementos simultáneos (los palcos tienen 10 y algunos ya están vendidos)
        String localidad = flujo(localidades.lista()).map(l -> l.getAsJsonObject())
                .filter(l -> l.get("disponibilidad").getAsInt() >= HILOS).map(l -> l.get("codigo").getAsString()).findFirst().orElseThrow();
        int inicial = disponibilidad(localidad);
        String r = "PRUEBA-FIFA-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        prueba.comprobar("decrementar 2 baja la disponibilidad a " + (inicial - 2),
                cambiar("decrementar", localidad, 2, r).http() == 200 && disponibilidad(localidad) == inicial - 2);
        Respuesta repetida = cambiar("decrementar", localidad, 2, r);
        prueba.comprobar("repetir la misma referencia no vuelve a bajar (repetida)", repetida.http() == 200
                && repetida.datos().get("repetida").getAsBoolean() && disponibilidad(localidad) == inicial - 2);
        prueba.comprobar("la misma referencia con otra cantidad responde 409 FIFA-004",
                cambiar("decrementar", localidad, 3, r).es(409, "FIFA-004"));
        prueba.comprobar("pedir más de lo disponible responde 409 FIFA-003",
                cambiar("decrementar", localidad, inicial, r + "-X").es(409, "FIFA-003"));
        String ruta = "localidades/" + localidad + "/decrementar";
        prueba.comprobar("una cantidad como texto responde 400 DATA-001",
                post(ruta, "{\"cantidad\":\"2\",\"referencia\":\"" + r + "-T\"}").es(400, "DATA-001"));
        prueba.comprobar("una cantidad con decimales responde 400 DATA-001",
                post(ruta, "{\"cantidad\":2.5,\"referencia\":\"" + r + "-T\"}").es(400, "DATA-001"));
        prueba.comprobar("una cantidad 0 responde 400 DATA-001", cambiar("decrementar", localidad, 0, r + "-0").es(400, "DATA-001"));
        prueba.comprobar("sin cuerpo responde 400 DATA-001", post(ruta, null).es(400, "DATA-001"));

        prueba.comprobar("reintegrar devuelve la disponibilidad a " + inicial,
                cambiar("reintegrar", localidad, 2, r).http() == 200 && disponibilidad(localidad) == inicial);
        repetida = cambiar("reintegrar", localidad, 2, r);
        prueba.comprobar("repetir el reintegro no vuelve a sumar (repetida)", repetida.http() == 200
                && repetida.datos().get("repetida").getAsBoolean() && disponibilidad(localidad) == inicial);
        prueba.comprobar("reintegrar una venta que no existe responde 404 FIFA-005",
                cambiar("reintegrar", localidad, 2, r + "-NADA").es(404, "FIFA-005"));
        prueba.comprobar("una localidad que no existe responde 404 FIFA-002", get("localidades/NO-EXISTE").es(404, "FIFA-002"));

        List<Integer> simultaneos = IntStream.range(0, HILOS).boxed()
                .map(i -> java.util.concurrent.CompletableFuture.supplyAsync(
                        () -> cambiar("decrementar", localidad, 1, r + "-S" + i).http(), command -> new Thread(command).start()))
                .toList().stream().map(java.util.concurrent.CompletableFuture::join).toList();
        prueba.comprobar(HILOS + " decrementos simultáneos dan OK y bajan exactamente " + HILOS,
                simultaneos.stream().allMatch(e -> e == 200) && disponibilidad(localidad) == inicial - HILOS);
        IntStream.range(0, HILOS).forEach(i -> cambiar("reintegrar", localidad, 1, r + "-S" + i));
        prueba.comprobar("al reintegrarlos la disponibilidad vuelve a " + inicial, disponibilidad(localidad) == inicial);

        Respuesta creado = post("partidos", "{\"codigo\":\"par-tsf\",\"equipoLocal\":\"Ecuador\",\"equipoVisitante\":\"Perú\","
                + "\"fechaHora\":\"2027-07-01T18:00:00\",\"estadioCodigo\":\"EST-001\",\"localidades\":[{\"codigo\":\"L-PAR-TSF-1\","
                + "\"descripcion\":\"Palco\",\"capacidad\":10,\"precioBase\":50.00}]}");
        prueba.comprobar("sincronizar crea el partido PAR-TSF con su localidad", creado.http() == 200
                && creado.datos().get("codigo").getAsString().equals("PAR-TSF") && disponibilidad("L-PAR-TSF-1") == 10);
        prueba.comprobar("una fecha inválida responde 400 DATA-001", post("partidos", "{\"codigo\":\"PAR-TSG\",\"equipoLocal\":\"A\","
                + "\"equipoVisitante\":\"B\",\"fechaHora\":\"ayer\",\"estadioCodigo\":\"EST-001\"}").es(400, "DATA-001"));
        prueba.comprobar("eliminar el partido sin ventas lo quita", enviar("DELETE", "partidos/PAR-TSF", null, ClienteRestPrueba.clave()).http() == 200
                && get("partidos/PAR-TSF").es(404, "FIFA-001"));
        prueba.terminar();
    }

    private static int disponibilidad(String localidad) {
        return get("localidades/" + localidad).datos().get("disponibilidad").getAsInt();
    }

    private static Respuesta cambiar(String operacion, String localidad, int cantidad, String referencia) {
        return post("localidades/" + localidad + "/" + operacion,
                "{\"cantidad\":" + cantidad + ",\"referencia\":\"" + referencia + "\"}");
    }

    private static java.util.stream.Stream<JsonElement> flujo(Iterable<JsonElement> lista) {
        return StreamSupport.stream(lista.spliterator(), false);
    }

    private static List<String> textos(Iterable<JsonElement> lista, String campo) {
        return flujo(lista).map(e -> e.getAsJsonObject().get(campo).getAsString()).toList();
    }
}
