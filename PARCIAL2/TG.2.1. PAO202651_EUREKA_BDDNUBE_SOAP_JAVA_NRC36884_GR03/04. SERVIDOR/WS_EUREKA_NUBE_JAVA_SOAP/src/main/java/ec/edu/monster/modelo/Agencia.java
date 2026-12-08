package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Agencia de EurekaBank en Quito (tabla agencias, script 07). Las coordenadas son WGS84 en grados
 * decimales; una agencia con coordenadas inválidas se excluye del resultado (MAP12).
 *
 * @author carlo
 */
public record Agencia(String codigo, String nombre, String direccion, String ciudad, String telefono,
        String correo, BigDecimal latitud, BigDecimal longitud, String horario, String servicios,
        String estado) {
}
