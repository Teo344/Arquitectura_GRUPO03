package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Cuenta con sus datos de consulta (RQF-003). Al bloquearla para una
 * transacción solo se leen codigo, codigoMoneda, saldo, estado, contador y codigoCliente; el
 * resto queda null. codigoCliente (v2) permite comprobar que la cuenta es del cliente de la
 * sesión (banca en línea). codigoIso: PEN (01) o USD (02).
 *
 * @author carlo
 */
public record Cuenta(String codigo, String titular, String codigoMoneda, String moneda,
        BigDecimal saldo, String estado, String sucursal, LocalDate fechaCreacion, int contador,
        String codigoCliente) {

    /** Código ISO de la moneda que entiende Frankfurter: 01 = PEN, 02 = USD. */
    public static String codigoIso(String codigoMoneda) {
        return "02".equals(codigoMoneda) ? "USD" : "PEN";
    }

    public String monedaIso() {
        return codigoIso(codigoMoneda);
    }
}
