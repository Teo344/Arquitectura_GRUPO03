package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.ClienteRestPrueba.enviar;
import static ec.edu.monster.pruebas.ClienteRestPrueba.get;

import ec.edu.monster.pruebas.ClienteRestPrueba.Respuesta;
import java.util.List;
import java.util.stream.StreamSupport;

/**
 * Prueba de las reglas de sujeto de crédito con los clientes de 03. BDD/DML/02_banco_carga_datos.sql: casos
 * aprobados y uno rechazado por cada regla, además de una cédula que no es cliente y la clave de API.
 * Necesita WS_BANCO_JAVA_REST desplegado.
 *
 * @author carlo
 */
public class PruebaSujetoCredito {

    private static final ClienteRestPrueba PRUEBA = new ClienteRestPrueba();

    public static void main(String[] args) {
        System.out.println("=== PruebaSujetoCredito ===");
        caso("1712345678", "Juan Perez", null);
        caso("1712345679", "Maria Gomez", null);
        caso("1709876542", "Carlos Lopez", null);
        caso("1712345680", "Pedro Ramirez (hombre de 22 años)", "HOMBRE_MENOR_25");
        caso("1712345681", "Ana Lopez (cliente inactivo)", "CLIENTE_INACTIVO");
        caso("1712345682", "Carlos Ruiz (crédito activo)", "CREDITO_ACTIVO");
        caso("1718765439", "Maria Garcia (sin depósito en el último mes)", "SIN_DEPOSITO_ULTIMO_MES");
        caso("9999999999", "cédula que no es cliente", "NO_CLIENTE");

        String ruta = "clientes/1712345678/sujeto-credito";
        PRUEBA.comprobar("sin X-Clave-Api responde 401 API-001", enviar("GET", ruta, null, null).es(401, "API-001"));
        PRUEBA.comprobar("con una clave equivocada responde 401 API-001", enviar("GET", ruta, null, "clave-equivocada").es(401, "API-001"));
        PRUEBA.comprobar("una cédula con letras responde 400 DATA-001", get("clientes/12AB/sujeto-credito").es(400, "DATA-001"));
        PRUEBA.terminar();
    }

    private static void caso(String cedula, String nombre, String motivo) {
        Respuesta r = get("clientes/" + cedula + "/sujeto-credito");
        List<String> motivos = StreamSupport.stream(r.datos().getAsJsonArray("motivos").spliterator(), false)
                .map(m -> m.getAsJsonObject().get("codigo").getAsString()).toList();
        boolean sujeto = r.datos().get("sujetoCredito").getAsBoolean();
        PRUEBA.comprobar(nombre + (motivo == null ? " es sujeto de crédito" : " no es sujeto: " + motivo),
                r.http() == 200 && (motivo == null ? sujeto && motivos.isEmpty() : !sujeto && motivos.contains(motivo)));
    }
}
