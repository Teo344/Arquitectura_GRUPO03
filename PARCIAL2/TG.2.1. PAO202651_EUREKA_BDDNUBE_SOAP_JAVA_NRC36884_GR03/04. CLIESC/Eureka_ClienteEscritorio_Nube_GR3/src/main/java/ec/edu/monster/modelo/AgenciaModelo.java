package ec.edu.monster.modelo;

import java.math.BigDecimal;

/** Agencia activa de EurekaBank con sus coordenadas (RF-11). */
public record AgenciaModelo(String codigo, String nombre, String direccion, String ciudad, String telefono,
        String horario, String servicios, BigDecimal latitud, BigDecimal longitud) {
}
