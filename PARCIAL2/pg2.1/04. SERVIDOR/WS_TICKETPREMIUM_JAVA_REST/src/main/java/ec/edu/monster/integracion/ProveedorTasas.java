package ec.edu.monster.integracion;

import java.math.BigDecimal;

/**
 * De dónde salen las tasas de cambio (las pruebas simulan Frankfurter caído).
 *
 * @author carlo
 */
@FunctionalInterface
public interface ProveedorTasas {

    /** fecha es yyyy-MM-dd. */
    record Tasa(BigDecimal valor, String fecha) {
    }

    /** CNV-001 si la moneda no existe; EXT-001 si el servicio no responde. */
    Tasa obtener(String origen, String destino);
}
