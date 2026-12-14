package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Localidad de un partido con disponibilidad y precio, según la Federación
 * (servicio 4). Su código (L-PAR-045-2) está dentro del código de cada asiento
 * (AS-L-PAR-045-2-A6).
 *
 * @author Mateo Criollo
 */
public record LocalidadFifa(String codigo, String descripcion, String partidoCodigo, int capacidad,
        int disponibilidad, BigDecimal precio) {

    /**
     * Localidad de la Federación a la que pertenece un asiento: el código del
     * asiento sin el prefijo "AS-" ni el sufijo "-<fila><número>".
     */
    public static String deAsiento(String asiento) {
        return asiento.substring(3, asiento.lastIndexOf('-'));
    }
}
