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
        System.out.println("=== PruebaConexion (ticketpremium_pg21) ===");
        ClienteRestPrueba prueba = new ClienteRestPrueba();
        prueba.comprobar("getInstancia devuelve siempre la misma instancia", ConexionBD.getInstancia() == ConexionBD.getInstancia());
        try (Connection a = ConexionBD.getInstancia().obtenerConexion(); Connection b = ConexionBD.getInstancia().obtenerConexion()) {
            prueba.comprobar("cada llamada entrega una conexión distinta", a != b);
            Map<String, Integer> esperados = new TreeMap<>(Map.of("Paises", 3, "Estadios", 16, "Localidades", 80, "Partidos", 104, "Asientos", 23920));
            for (Map.Entry<String, Integer> tabla : esperados.entrySet()) {
                prueba.comprobar(tabla.getKey() + " tiene " + tabla.getValue() + " registros",
                        UtilSql.entero(a, "SELECT COUNT(*) FROM " + tabla.getKey()).equals(tabla.getValue()));
            }
            prueba.comprobar("existen las columnas del complemento (06)", UtilSql.entero(a,
                    "SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND ((table_name = 'Asientos' AND column_name = 'ReservadoPor') "
                    + "OR (table_name = 'Facturas' AND column_name IN ('Estado', 'CreditoCodigo', 'TokenQr')) "
                    + "OR (table_name = 'DetallesFactura' AND column_name IN ('OcupanteNombre', 'OcupanteCedula')))") == 6);
            prueba.comprobar("hay un usuario ADMIN", UtilSql.entero(a, "SELECT COUNT(*) FROM Clientes WHERE Rol = 'ADMIN'") >= 1);
            prueba.comprobar("cada asiento es de una localidad del estadio de su partido", UtilSql.entero(a,
                    "SELECT COUNT(*) FROM Asientos a JOIN Partidos p ON p.Codigo = a.PartidoCodigo "
                    + "JOIN Localidades l ON l.Codigo = a.LocalidadCodigo WHERE l.EstadioCodigo <> p.EstadioCodigo") == 0);
        }
        prueba.terminar();
    }
}
