package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.ClienteRestPrueba.banco;
import static ec.edu.monster.pruebas.ClienteRestPrueba.cedulaNueva;
import static ec.edu.monster.pruebas.ClienteRestPrueba.delete;
import static ec.edu.monster.pruebas.ClienteRestPrueba.disponibilidad;
import static ec.edu.monster.pruebas.ClienteRestPrueba.esMio;
import static ec.edu.monster.pruebas.ClienteRestPrueba.get;
import static ec.edu.monster.pruebas.ClienteRestPrueba.libres;
import static ec.edu.monster.pruebas.ClienteRestPrueba.login;
import static ec.edu.monster.pruebas.ClienteRestPrueba.objetos;
import static ec.edu.monster.pruebas.ClienteRestPrueba.ocupante;
import static ec.edu.monster.pruebas.ClienteRestPrueba.post;
import static ec.edu.monster.pruebas.ClienteRestPrueba.reservar;
import static ec.edu.monster.pruebas.ClienteRestPrueba.simultaneas;
import static ec.edu.monster.pruebas.ClienteRestPrueba.texto;

import ec.edu.monster.datos.ConexionBD;
import ec.edu.monster.datos.UtilSql;
import ec.edu.monster.pruebas.ClienteRestPrueba.Respuesta;
import java.sql.Connection;
import java.util.List;

/**
 * Prueba de que una persona no ocupa dos asientos a la vez: se facturan varios asientos con ocupantes
 * distintos, y FAC-007 si una cédula se repite en la compra, ya tiene asiento en otra factura o en un
 * partido a la misma hora, o se asigna en dos compras simultáneas. Necesita los tres servidores
 * desplegados.
 *
 * @author carlo
 */
public class PruebaOcupantes {

    private static final String PARTIDO = "PAR-031";
    private static final String MARIA = "1712345679";

    public static void main(String[] args) throws Exception {
        System.out.println("=== PruebaOcupantes ===");
        ClienteRestPrueba prueba = new ClienteRestPrueba();
        String maria = login(MARIA, "cliente123");
        String pedro = login("1712345691", "cliente123");
        delete("carrito", maria);
        delete("carrito", pedro);
        String rosa = cedulaNueva();

        // En la misma compra
        List<String> a = libres(maria, PARTIDO, 5, 2);
        a.forEach(x -> reservar(maria, x));
        int disponibles = disponibilidad(maria, PARTIDO, 5);
        Respuesta r = comprar(maria, "EFECTIVO");
        prueba.comprobar("2 asientos sin ocupante (quedarían los dos para el comprador): 409 FAC-007", r.es(409, "FAC-007"));
        prueba.comprobar("el detalle dice qué cédula se repite", r.json().getAsJsonArray("detalles").get(0).getAsString().contains(MARIA));
        prueba.comprobar("la misma cédula en 2 asientos: 409 FAC-007",
                comprar(maria, "EFECTIVO", ocupante(a.get(0), rosa), ocupante(a.get(1), rosa)).es(409, "FAC-007"));
        prueba.comprobar("el comprador escrito en uno y por defecto en el otro: 409 FAC-007",
                comprar(maria, "EFECTIVO", ocupante(a.get(0), MARIA)).es(409, "FAC-007"));
        prueba.comprobar("los rechazos dejan los asientos en el carrito y no tocan la Federación",
                a.stream().allMatch(x -> esMio(maria, PARTIDO, x)) && disponibilidad(maria, PARTIDO, 5) == disponibles);
        r = comprar(maria, "EFECTIVO", ocupante(a.get(0), rosa), ocupante(a.get(1), cedulaNueva()));
        prueba.comprobar("los mismos 2 asientos con ocupantes distintos se facturan juntos", r.ok() && r.datos().get("asientos").getAsInt() == 2);

        nombres(prueba, pedro);

        // Contra otras facturas
        String otro = libres(pedro, PARTIDO, 5, 1).get(0);
        reservar(pedro, otro);
        prueba.comprobar("otro cliente no puede darle un segundo asiento en el mismo partido: 409 FAC-007",
                comprar(pedro, "EFECTIVO", ocupante(otro, rosa)).es(409, "FAC-007"));
        delete("carrito", pedro);
        comprobarHorarios(prueba, pedro, rosa);

        // El comprador ocupa el asiento sin ocupante si todavía no tiene uno a esa hora
        String libre = partidoSin(MARIA);
        String propio = libres(maria, libre, 5, 1).get(0);
        reservar(maria, propio);
        r = comprar(maria, "EFECTIVO");
        prueba.comprobar("un asiento sin ocupante queda para el comprador (" + libre + ")",
                r.ok() && objetos(r.datos().get("detalles")).allMatch(d -> texto(d, "ocupanteCedula").equals(MARIA)));

        facturaQr(prueba, pedro);
        for (int vez = 1; vez <= 5; vez++) {
            comprasSimultaneas(prueba, maria, pedro);
        }
        prueba.terminar();
    }

    /** Con asiento en PAR-031: otro partido a otra hora se puede, uno a la misma hora no. */
    private static void comprobarHorarios(ClienteRestPrueba prueba, String token, String cedula) throws Exception {
        String asiento = libres(token, "PAR-032", 5, 1).get(0);
        reservar(token, asiento);
        prueba.comprobar("en un partido a otra hora (PAR-032) sí puede tener asiento", comprar(token, "EFECTIVO", ocupante(asiento, cedula)).ok());

        List<String> mismaHora;
        try (Connection cn = ConexionBD.getInstancia().obtenerConexion()) {
            mismaHora = UtilSql.lista(cn, "SELECT TOP 2 [Codigo] FROM [dbo].[Partidos] WHERE [FechaHora] = (SELECT TOP 1 [FechaHora] "
                    + "FROM [dbo].[Partidos] GROUP BY [FechaHora] HAVING COUNT(*) > 1 ORDER BY [FechaHora]) ORDER BY [Codigo]", rs -> rs.getString(1));
        }
        List<String> asientos = mismaHora.stream().map(p -> libres(token, p, 5, 1).get(0)).toList();
        String persona = cedulaNueva();
        asientos.forEach(x -> reservar(token, x));
        prueba.comprobar("dos partidos a la misma hora " + mismaHora + " para una persona: 409 FAC-007",
                comprar(token, "EFECTIVO", ocupante(asientos.get(0), persona), ocupante(asientos.get(1), persona)).es(409, "FAC-007"));
        delete("carrito/asientos/" + asientos.get(1), token);
        prueba.comprobar("con uno solo de los dos partidos sí", comprar(token, "EFECTIVO", ocupante(asientos.get(0), persona)).ok());
        reservar(token, asientos.get(1));
        Respuesta r = comprar(token, "EFECTIVO", ocupante(asientos.get(1), persona));
        prueba.comprobar("y después el otro: 409 FAC-007 indicando que se juega a la misma hora",
                r.es(409, "FAC-007") && r.json().getAsJsonArray("detalles").get(0).getAsString().endsWith("a la misma hora"));
        delete("carrito", token);
    }

    private static void nombres(ClienteRestPrueba prueba, String token) {
        String asiento = libres(token, PARTIDO, 5, 1).get(0);
        reservar(token, asiento);
        String ocupante = ocupante(asiento, cedulaNueva());
        for (String nombre : List.of("Juan123", "12345", "Ana@Perez", "Luis_Mora", "Eva <b>", "-Ana", "...")) {
            Respuesta r = comprar(token, "EFECTIVO", ocupante.replace("Ocupante de Prueba", nombre));
            prueba.comprobar("el nombre " + nombre + " responde 400 FAC-003 con el motivo", r.es(400, "FAC-003") && r.json().has("detalles"));
        }
        String valido = "Ma. José Ñandú-O'Neill";
        Respuesta r = comprar(token, "EFECTIVO", ocupante.replace("Ocupante de Prueba", valido));
        prueba.comprobar("el nombre " + valido + " es válido",
                r.ok() && objetos(r.datos().get("detalles")).allMatch(d -> texto(d, "ocupanteNombre").equals(valido)));
    }

    /** Una factura PENDIENTE_QR ocupa a la persona; al anularse la libera. */
    private static void facturaQr(ClienteRestPrueba prueba, String token) {
        String persona = cedulaNueva();
        List<String> asientos = libres(token, PARTIDO, 5, 2);
        reservar(token, asientos.get(0));
        Respuesta factura = comprar(token, "QR", ocupante(asientos.get(0), persona));
        reservar(token, asientos.get(1));
        prueba.comprobar("una factura pendiente de pago QR también cuenta: 409 FAC-007",
                factura.ok() && comprar(token, "EFECTIVO", ocupante(asientos.get(1), persona)).es(409, "FAC-007"));
        banco("PUT", "api/cobros-qr/" + texto(factura.datos().getAsJsonObject("qr"), "token") + "/anular");
        get("facturas/" + texto(factura.datos(), "numero"), token);
        prueba.comprobar("al anularse esa factura la persona queda libre", comprar(token, "EFECTIVO", ocupante(asientos.get(1), persona)).ok());
    }

    private static void comprasSimultaneas(ClienteRestPrueba prueba, String maria, String pedro) {
        String persona = cedulaNueva();
        List<String> asientos = libres(maria, PARTIDO, 5, 2);
        reservar(maria, asientos.get(0));
        reservar(pedro, asientos.get(1));
        int disponibles = disponibilidad(maria, PARTIDO, 5);
        List<Respuesta> compras = simultaneas(List.of(() -> comprar(maria, "EFECTIVO", ocupante(asientos.get(0), persona)),
                () -> comprar(pedro, "EFECTIVO", ocupante(asientos.get(1), persona))));
        prueba.comprobar("dos clientes asignan a la misma persona a la vez: una factura y un 409 FAC-007",
                compras.stream().filter(Respuesta::ok).count() == 1 && compras.stream().filter(r -> r.es(409, "FAC-007")).count() == 1);
        prueba.comprobar("la compra rechazada se compensa: la Federación bajó exactamente 1", disponibilidad(maria, PARTIDO, 5) == disponibles - 1);
        delete("carrito", maria);
        delete("carrito", pedro);
    }

    /** Un partido a cuya hora la persona todavía no ocupa ningún asiento. */
    private static String partidoSin(String cedula) throws Exception {
        try (Connection cn = ConexionBD.getInstancia().obtenerConexion()) {
            return UtilSql.uno(cn, "SELECT TOP 1 p.[Codigo] FROM [dbo].[Partidos] p WHERE p.[FechaHora] NOT IN (SELECT x.[FechaHora] "
                    + "FROM [dbo].[DetallesFactura] d JOIN [dbo].[Facturas] f ON f.[Numero] = d.[FacturaNumero] "
                    + "JOIN [dbo].[Asientos] a ON a.[Codigo] = d.[AsientoCodigo] JOIN [dbo].[Partidos] x ON x.[Codigo] = a.[PartidoCodigo] "
                    + "WHERE d.[OcupanteCedula] = ? AND f.[Estado] <> N'ANULADA') ORDER BY p.[Codigo] DESC", rs -> rs.getString(1), cedula);
        }
    }

    private static Respuesta comprar(String token, String forma, String... ocupantes) {
        return post("facturas", token, "{\"formaPago\":\"" + forma + "\",\"ocupantes\":[" + String.join(",", ocupantes) + "]}");
    }
}
