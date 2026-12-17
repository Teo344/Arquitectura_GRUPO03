package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.ClienteRestPrueba.delete;
import static ec.edu.monster.pruebas.ClienteRestPrueba.enviar;
import static ec.edu.monster.pruebas.ClienteRestPrueba.get;
import static ec.edu.monster.pruebas.ClienteRestPrueba.libres;
import static ec.edu.monster.pruebas.ClienteRestPrueba.login;
import static ec.edu.monster.pruebas.ClienteRestPrueba.objetos;
import static ec.edu.monster.pruebas.ClienteRestPrueba.ocupantes;
import static ec.edu.monster.pruebas.ClienteRestPrueba.post;
import static ec.edu.monster.pruebas.ClienteRestPrueba.reservar;
import static ec.edu.monster.pruebas.ClienteRestPrueba.texto;

import ec.edu.monster.pruebas.ClienteRestPrueba.Respuesta;
import java.util.List;
import java.util.UUID;

/**
 * Prueba de las sesiones y los roles, y del CRUD del ADMIN con sus reglas (códigos repetidos, registros
 * relacionados y dependientes). Borra lo que crea. Necesita TicketPremium y la Federación desplegados.
 *
 * @author carlo
 */
public class PruebaPermisos {

    public static void main(String[] args) {
        System.out.println("=== PruebaPermisos ===");
        ClienteRestPrueba prueba = new ClienteRestPrueba();
        prueba.comprobar("sin token responde 401 AUTH-003", get("carrito", null).es(401, "AUTH-003"));
        prueba.comprobar("con un token inventado responde 401 AUTH-003", get("carrito", UUID.randomUUID().toString()).es(401, "AUTH-003"));
        prueba.comprobar("una contraseña equivocada responde 401 AUTH-001",
                post("autenticacion/login", null, "{\"usuario\":\"1712345678\",\"clave\":\"otra\"}").es(401, "AUTH-001"));

        String juan = login("1712345678", "cliente123");
        String admin = login("monster@ticketpremium.com", "Monster9");
        prueba.comprobar("CLIENTE: crear un país responde 403 AUTH-005", rechazado(post("paises", juan, "{\"codigo\":\"XX\",\"nombre\":\"X\"}")));
        prueba.comprobar("CLIENTE: listar clientes responde 403", rechazado(get("clientes", juan)));
        prueba.comprobar("CLIENTE: el reporte de ventas responde 403", rechazado(get("reportes/ventas/PAR-013", juan)));
        prueba.comprobar("CLIENTE: eliminar un partido responde 403", rechazado(delete("partidos/PAR-013", juan)));
        prueba.comprobar("CLIENTE: facturar a nombre de otro cliente responde 403",
                rechazado(post("facturas", juan, "{\"formaPago\":\"EFECTIVO\",\"clienteCedula\":\"1712345691\"}")));
        prueba.comprobar("CLIENTE: consultar los países sí se puede", get("paises", juan).ok());

        // Una factura de Pedro Usuario
        String pedro = login("pedro@email.com", "cliente123");
        delete("carrito", pedro);
        List<String> asiento = libres(pedro, "PAR-026", 4, 1);
        reservar(pedro, asiento.get(0));
        String factura = texto(post("facturas", pedro, "{\"formaPago\":\"EFECTIVO\"," + ocupantes(asiento) + "}").datos(), "numero");
        prueba.comprobar("la factura de otro cliente responde 404 FAC-001", get("facturas/" + factura, juan).es(404, "FAC-001"));
        prueba.comprobar("el filtro por cédula de un CLIENTE solo muestra las suyas",
                objetos(get("facturas?cedula=1712345691", juan).lista()).allMatch(f -> texto(f, "clienteCedula").equals("1712345678")));
        prueba.comprobar("el ADMIN sí ve la factura", get("facturas/" + factura, admin).ok());

        crud(prueba, admin);
        clientes(prueba, admin);

        prueba.comprobar("después de cerrar sesión el token responde 401",
                post("autenticacion/logout", juan, null).ok() && get("carrito", juan).http() == 401);
        prueba.terminar();
    }

    private static void crud(ClienteRestPrueba prueba, String admin) {
        prueba.comprobar("ADMIN crea el país TST",
                post("paises", admin, "{\"codigo\":\"TST\",\"nombre\":\"País de prueba\",\"continente\":\"América\"}").ok());
        prueba.comprobar("crear otra vez el país TST responde 409 REC-002",
                post("paises", admin, "{\"codigo\":\"TST\",\"nombre\":\"Otro\"}").es(409, "REC-002"));
        prueba.comprobar("ADMIN crea el estadio EST-TST", post("estadios", admin, "{\"codigo\":\"EST-TST\",\"nombre\":\"Estadio de prueba\","
                + "\"ciudad\":\"Quito\",\"capacidadTotal\":1000,\"paisCodigo\":\"TST\"}").ok());
        prueba.comprobar("un estadio con un país que no existe responde 404 REC-004", post("estadios", admin,
                "{\"codigo\":\"EST-TS2\",\"nombre\":\"X\",\"capacidadTotal\":10,\"paisCodigo\":\"NOPE\"}").es(404, "REC-004"));
        prueba.comprobar("ADMIN crea la localidad L-TST-1", post("localidades", admin, "{\"codigo\":\"L-TST-1\",\"descripcion\":\"Palco de prueba\","
                + "\"capacidad\":100,\"precioBase\":50.00,\"estadioCodigo\":\"EST-TST\"}").ok());
        Respuesta r = post("partidos", admin, "{\"codigo\":\"PAR-TST\",\"equipoLocal\":\"Ecuador\",\"equipoVisitante\":\"Perú\","
                + "\"fechaHora\":\"2026-07-01T18:00\",\"estadioCodigo\":\"EST-TST\"}");
        prueba.comprobar("ADMIN crea el partido PAR-TST con sus 10 asientos", r.ok() && r.datos().get("asientos").getAsInt() == 10);
        r = enviar("PUT", "partidos/PAR-TST", admin, "{\"equipoLocal\":\"Ecuador\",\"equipoVisitante\":\"Chile\","
                + "\"fechaHora\":\"2026-07-02T20:00\",\"estadioCodigo\":\"EST-TST\"}");
        prueba.comprobar("ADMIN actualiza el partido", r.ok() && texto(r.datos(), "equipoVisitante").equals("Chile"));
        prueba.comprobar("una fecha inválida responde 400 DATA-001", post("partidos", admin, "{\"codigo\":\"PAR-TST2\",\"equipoLocal\":\"A\","
                + "\"equipoVisitante\":\"B\",\"fechaHora\":\"ayer\",\"estadioCodigo\":\"EST-TST\"}").es(400, "DATA-001"));
        prueba.comprobar("eliminar el país con estadios responde 409 REC-003", dependientes(delete("paises/TST", admin)));
        prueba.comprobar("eliminar el estadio con localidades responde 409 REC-003", dependientes(delete("estadios/EST-TST", admin)));
        prueba.comprobar("eliminar la localidad con asientos responde 409 REC-003", dependientes(delete("localidades/L-TST-1", admin)));
        prueba.comprobar("eliminar un partido con ventas (PAR-026) responde 409 REC-003", dependientes(delete("partidos/PAR-026", admin)));
        prueba.comprobar("ADMIN elimina el partido, la localidad, el estadio y el país de prueba", delete("partidos/PAR-TST", admin).ok()
                && delete("localidades/L-TST-1", admin).ok() && delete("estadios/EST-TST", admin).ok() && delete("paises/TST", admin).ok());
        prueba.comprobar("el país eliminado responde 404 REC-001", get("paises/TST", admin).es(404, "REC-001"));
    }

    private static void clientes(ClienteRestPrueba prueba, String admin) {
        prueba.comprobar("ADMIN crea el cliente 1799999999", post("clientes", admin, "{\"cedula\":\"1799999999\",\"nombre\":\"Cliente\","
                + "\"apellido\":\"Prueba\",\"fechaNacimiento\":\"1990-01-01\",\"genero\":\"femenino\",\"email\":\"cliente.prueba@email.com\","
                + "\"clave\":\"prueba123\"}").ok());
        prueba.comprobar("otro cliente con el mismo correo responde 409 CLI-002", post("clientes", admin, "{\"cedula\":\"1799999998\","
                + "\"nombre\":\"Otro\",\"apellido\":\"Prueba\",\"fechaNacimiento\":\"1990-01-01\",\"email\":\"cliente.prueba@email.com\","
                + "\"clave\":\"prueba123\"}").es(409, "CLI-002"));
        Respuesta r = post("autenticacion/login", null, "{\"usuario\":\"cliente.prueba@email.com\",\"clave\":\"prueba123\"}");
        prueba.comprobar("el cliente nuevo inicia sesión con su correo (BCrypt)", r.ok() && texto(r.datos(), "rol").equals("CLIENTE"));
        prueba.comprobar("ADMIN elimina el cliente sin facturas", delete("clientes/1799999999", admin).ok());
        prueba.comprobar("eliminar un cliente con facturas responde 409 REC-003", dependientes(delete("clientes/1712345691", admin)));
    }

    private static boolean rechazado(Respuesta r) {
        return r.es(403, "AUTH-005");
    }

    private static boolean dependientes(Respuesta r) {
        return r.es(409, "REC-003");
    }
}
