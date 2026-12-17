package ec.edu.monster.pruebas;

import ec.edu.monster.datos.ConexionBD;
import ec.edu.monster.datos.UtilSql;
import java.sql.Connection;
import java.util.Map;

/**
 * Prueba del singleton de conexión contra BancoDB. Solo cuenta tablas que el sistema no modifica.
 *
 * @author carlo
 */
public class PruebaConexion {

    public static void main(String[] args) throws Exception {
        System.out.println("=== PruebaConexion (BancoDB) ===");
        ClienteRestPrueba prueba = new ClienteRestPrueba();
        prueba.comprobar("getInstancia devuelve siempre la misma instancia", ConexionBD.getInstancia() == ConexionBD.getInstancia());
        try (Connection a = ConexionBD.getInstancia().obtenerConexion(); Connection b = ConexionBD.getInstancia().obtenerConexion()) {
            prueba.comprobar("cada llamada entrega una conexión distinta", a != b);
            for (Map.Entry<String, Integer> tabla : Map.of("Clientes", 10, "Cuentas", 11).entrySet()) {
                prueba.comprobar(tabla.getKey() + " tiene " + tabla.getValue() + " registros",
                        UtilSql.entero(a, "SELECT COUNT(*) FROM [dbo].[" + tabla.getKey() + "]").equals(tabla.getValue()));
            }
            prueba.comprobar("existen las tablas CobrosQr y PagosQr del complemento",
                    UtilSql.entero(a, "SELECT COUNT(*) FROM sys.tables WHERE name IN (N'CobrosQr', N'PagosQr')") == 2);
            prueba.comprobar("existe la cuenta de TicketPremium 90000001",
                    UtilSql.entero(a, "SELECT COUNT(*) FROM [dbo].[Cuentas] WHERE [Numero] = ?", "90000001") == 1);
        }
        prueba.terminar();
    }
}
