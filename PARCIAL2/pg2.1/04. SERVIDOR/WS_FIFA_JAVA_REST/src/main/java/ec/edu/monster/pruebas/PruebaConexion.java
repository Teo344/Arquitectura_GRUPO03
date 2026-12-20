package ec.edu.monster.pruebas;

import ec.edu.monster.datos.ConexionBD;
import ec.edu.monster.datos.UtilSql;
import java.sql.Connection;
import java.util.Map;

/**
 * Prueba del singleton de conexión contra FifaDB. Solo cuenta tablas que el sistema no modifica.
 *
 * @author carlo
 */
public class PruebaConexion {

    public static void main(String[] args) throws Exception {
        System.out.println("=== PruebaConexion (fifa_pg21) ===");
        ClienteRestPrueba prueba = new ClienteRestPrueba();
        prueba.comprobar("getInstancia devuelve siempre la misma instancia", ConexionBD.getInstancia() == ConexionBD.getInstancia());
        try (Connection a = ConexionBD.getInstancia().obtenerConexion(); Connection b = ConexionBD.getInstancia().obtenerConexion()) {
            prueba.comprobar("cada llamada entrega una conexión distinta", a != b);
            for (Map.Entry<String, Integer> tabla : Map.of("PartidosFutbol", 104, "LocalidadesPartido", 520, "Asientos", 23920).entrySet()) {
                prueba.comprobar(tabla.getKey() + " tiene " + tabla.getValue() + " registros",
                        UtilSql.entero(a, "SELECT COUNT(*) FROM " + tabla.getKey()).equals(tabla.getValue()));
            }
            prueba.comprobar("existe la tabla MovimientosDisponibilidad del complemento",
                    UtilSql.entero(a, "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'MovimientosDisponibilidad'") == 1);
            prueba.comprobar("no quedan nombres de equipos dañados", UtilSql.entero(a,
                    "SELECT COUNT(*) FROM PartidosFutbol WHERE EquipoLocal LIKE '%áá%' OR EquipoVisitante LIKE '%áá%' "
                    + "OR EquipoLocal LIKE '%íí%' OR EquipoVisitante LIKE '%íí%'") == 0);
        }
        prueba.terminar();
    }
}
