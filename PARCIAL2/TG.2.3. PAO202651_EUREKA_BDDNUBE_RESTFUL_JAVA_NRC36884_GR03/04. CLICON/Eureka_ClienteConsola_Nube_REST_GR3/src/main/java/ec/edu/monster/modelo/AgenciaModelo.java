package ec.edu.monster.modelo;

import java.math.BigDecimal;

/** Agencia activa de EurekaBank (RF-11). */
public record AgenciaModelo(String codigo, String nombre, String direccion, String telefono, String horario,
        String servicios, BigDecimal latitud, BigDecimal longitud) {
}
