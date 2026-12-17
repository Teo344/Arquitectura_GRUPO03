package ec.edu.monster.pruebas;

import ec.edu.monster.datos.ConexionBD;
import ec.edu.monster.datos.UtilSql;
import java.sql.Connection;
import java.util.Map;
import java.util.TreeMap;

/**
 * Prueba del singleton de conexión contra TicketPremiumDB. Solo cuenta tablas que el sistema no
 * modifica.
 *
 * @author carlo
 */
public class PruebaConexion {

    public static void main(String[] args) throws Exception {
        System.out.println("=== PruebaConexion (TicketPremiumDB) ===");
        ClienteRestPrueba prueba = new ClienteRestPrueba();
        prueba.comprobar("getInstancia devuelve siempre la misma instancia", ConexionBD.getInstancia() == ConexionBD.getInstancia());
        try (Connection a = ConexionBD.getInstancia().obtenerConexion(); Connection b = ConexionBD.getInstancia().obtenerConexion()) {
            prueba.comprobar("cada llamada entrega una conexión distinta", a != b);
            Map<String, Integer> esperados = new TreeMap<>(Map.of("Paises", 3, "Estadios", 16, "Localidades", 80, "Partidos", 104, "Asientos", 23920));
            for (Map.Entry<String, Integer> tabla : esperados.entrySet()) {
                prueba.comprobar(tabla.getKey() + " tiene " + tabla.getValue() + " registros",
                        UtilSql.entero(a, "SELECT COUNT(*) FROM [dbo].[" + tabla.getKey() + "]").equals(tabla.getValue()));
            }
            prueba.comprobar("existen las columnas del complemento (06)", UtilSql.entero(a,
                    "SELECT COUNT(*) FROM sys.columns WHERE (object_id = OBJECT_ID(N'dbo.Asientos') AND name = N'ReservadoPor') "
                    + "OR (object_id = OBJECT_ID(N'dbo.Facturas') AND name IN (N'Estado', N'CreditoCodigo', N'TokenQr')) "
                    + "OR (object_id = OBJECT_ID(N'dbo.DetallesFactura') AND name IN (N'OcupanteNombre', N'OcupanteCedula'))") == 6);
            prueba.comprobar("hay un usuario ADMIN", UtilSql.entero(a, "SELECT COUNT(*) FROM [dbo].[Clientes] WHERE [Rol] = N'ADMIN'") >= 1);
            prueba.comprobar("cada asiento es de una localidad del estadio de su partido", UtilSql.entero(a,
                    "SELECT COUNT(*) FROM [dbo].[Asientos] a JOIN [dbo].[Partidos] p ON p.[Codigo] = a.[PartidoCodigo] "
                    + "JOIN [dbo].[Localidades] l ON l.[Codigo] = a.[LocalidadCodigo] WHERE l.[EstadioCodigo] <> p.[EstadioCodigo]") == 0);
        }
        prueba.terminar();
    }
}
