package ec.edu.monster.pruebas;

import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.servicios.ServicioValidacion;
import java.util.Collections;
import java.util.List;

/**
 * Comprueba las reglas de entrada del decremento, sin base de datos ni
 * servidor: java -cp target/classes ec.edu.monster.pruebas.PruebaValidacionDecremento
 *
 * @author Mateo Criollo
 */
public class PruebaValidacionDecremento {

    public static void main(String[] args) throws ExcepcionServicio {
        List<String> ok = ServicioValidacion.asientos(2, List.of(" AS-L-PAR-045-2-A6", "AS-L-PAR-045-2-A7"));
        if (!ok.equals(List.of("AS-L-PAR-045-2-A6", "AS-L-PAR-045-2-A7"))) {
            throw new AssertionError("Asientos válidos: " + ok);
        }
        ServicioValidacion.asientos(null, List.of("AS-L-PAR-045-2-A6"));
        rechaza("lista vacía", null, List.of());
        rechaza("sin lista", 1, null);
        rechaza("repetido", null, List.of("AS-1", "AS-1"));
        rechaza("cantidad distinta", 3, List.of("AS-1", "AS-2"));
        rechaza("código con comillas", null, List.of("AS-1' OR '1'='1"));
        rechaza("demasiados", null, Collections.nCopies(ServicioValidacion.MAXIMO_ASIENTOS + 1, "AS-1"));
        System.out.println("OK: el decremento valida su entrada");
    }

    private static void rechaza(String caso, Integer cantidad, List<String> asientos) {
        try {
            ServicioValidacion.asientos(cantidad, asientos);
        } catch (ExcepcionServicio e) {
            return;
        }
        throw new AssertionError("Debió rechazarse: " + caso);
    }
}
