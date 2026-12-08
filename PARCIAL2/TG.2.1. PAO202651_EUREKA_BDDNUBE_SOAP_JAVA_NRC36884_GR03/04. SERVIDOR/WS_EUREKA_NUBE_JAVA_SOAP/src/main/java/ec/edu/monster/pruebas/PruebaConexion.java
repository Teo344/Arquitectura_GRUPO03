package ec.edu.monster.pruebas;

import ec.edu.monster.datos.ConexionBD;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Map;

/**
 * Prueba del singleton de conexión (pool HikariCP) contra la BD de db.properties: AWS RDS por el
 * túnel (127.0.0.1:3307) o un MySQL local. Los conteos son los de la base v2 recién cargada
 * (scripts 01-03 y 05-07), solo de tablas que el sistema no modifica: 15 tablas en total.
 *
 * @author carlo
 */
public class PruebaConexion {

    private static int fallidas = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("=== PruebaConexion ===");
        comprobar("getInstancia devuelve siempre la misma instancia",
                ConexionBD.getInstancia() == ConexionBD.getInstancia());

        Map<String, Integer> esperados = Map.ofEntries(Map.entry("moneda", 2), Map.entry("tipomovimiento", 12),
                Map.entry("sucursal", 7), Map.entry("empleado", 16), Map.entry("usuario", 13),
                Map.entry("cliente", 25), Map.entry("cuenta", 14), Map.entry("usuario_cliente", 10),
                Map.entry("establecimientos", 3), Map.entry("agencias", 9));
        try (Connection a = ConexionBD.getInstancia().obtenerConexion();
                Connection b = ConexionBD.getInstancia().obtenerConexion()) {
            comprobar("cada llamada entrega una conexión distinta", a != b);
            try (Statement st = a.createStatement()) {
                for (Map.Entry<String, Integer> tabla : esperados.entrySet()) {
                    try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + tabla.getKey())) {
                        rs.next();
                        comprobar(tabla.getKey() + " tiene " + tabla.getValue() + " registros",
                                rs.getInt(1) == tabla.getValue());
                    }
                }
            }
        }

        System.out.println(fallidas == 0 ? "PRUEBA APROBADA" : "PRUEBA REPROBADA (" + fallidas + " fallas)");
    }

    private static void comprobar(String descripcion, boolean correcto) {
        if (!correcto) {
            fallidas++;
        }
        System.out.println((correcto ? "[OK]    " : "[FALLA] ") + descripcion);
    }
}
