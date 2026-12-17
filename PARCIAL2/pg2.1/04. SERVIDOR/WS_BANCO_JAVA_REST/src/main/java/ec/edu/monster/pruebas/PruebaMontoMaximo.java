package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.ClienteRestPrueba.get;

import ec.edu.monster.datos.ConexionBD;
import ec.edu.monster.datos.UtilSql;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;
import java.util.TreeMap;

/**
 * Prueba del monto máximo de crédito: ((promedio de depósitos de 3 meses − promedio de retiros de 3
 * meses) × 30 %) × 6. Compara lo que responde el servidor con el cálculo hecho aquí directamente
 * sobre BancoDB y con los valores esperados de los datos de prueba. Necesita WS_BANCO_JAVA_REST.
 *
 * @author carlo
 */
public class PruebaMontoMaximo {

    public static void main(String[] args) throws SQLException {
        System.out.println("=== PruebaMontoMaximo ===");
        ClienteRestPrueba prueba = new ClienteRestPrueba();
        Map<String, String> casos = new TreeMap<>(Map.of("1712345678", "2250.00", "1712345679", "360.00", "1709876542", "1260.00",
                "1712345683", "2700.00", "1712345691", "1080.00"));
        for (Map.Entry<String, String> caso : casos.entrySet()) {
            BigDecimal servidor = get("clientes/" + caso.getKey() + "/monto-maximo").datos().get("montoMaximo").getAsBigDecimal();
            BigDecimal calculado = calcular(caso.getKey());
            prueba.comprobar(caso.getKey() + ": servidor " + servidor + " = cálculo directo " + calculado + " = esperado " + caso.getValue(),
                    servidor.compareTo(calculado) == 0 && servidor.compareTo(new BigDecimal(caso.getValue())) == 0);
        }
        prueba.comprobar("una cédula que no es cliente responde 404 CLI-001", get("clientes/9999999999/monto-maximo").es(404, "CLI-001"));
        prueba.terminar();
    }

    /** Los promedios son por movimiento, sobre las cuentas del cliente y los últimos 3 meses. */
    private static BigDecimal calcular(String cedula) throws SQLException {
        try (Connection cn = ConexionBD.getInstancia().obtenerConexion()) {
            BigDecimal diferencia = UtilSql.uno(cn, "SELECT ISNULL(AVG(CASE WHEN m.[Tipo] = N'DEP' THEN m.[Monto] END), 0), "
                    + "ISNULL(AVG(CASE WHEN m.[Tipo] = N'RET' THEN m.[Monto] END), 0) "
                    + "FROM [dbo].[Movimientos] m JOIN [dbo].[Cuentas] cu ON cu.[Numero] = m.[CuentaNumero] "
                    + "JOIN [dbo].[Clientes] cl ON cl.[Id] = cu.[ClienteId] "
                    + "WHERE cl.[Cedula] = ? AND m.[Fecha] >= DATEADD(MONTH, -3, SYSDATETIME())",
                    rs -> redondear(rs.getBigDecimal(1)).subtract(redondear(rs.getBigDecimal(2))), cedula);
            return diferencia.signum() <= 0 ? BigDecimal.ZERO : redondear(diferencia.multiply(new BigDecimal("1.80")));
        }
    }

    private static BigDecimal redondear(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }
}
