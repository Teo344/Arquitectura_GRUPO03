package ec.edu.monster.modelo;

/**
 * Los dos actores de EurekaBank v2. El login recibe el tipo y el token lleva el rol; cada
 * operación del núcleo lo comprueba (AUTH-005 si no corresponde).
 * <ul>
 *   <li>CAJERO: empleado de ventanilla (tabla usuario, SHA-256). Opera cualquier cuenta.</li>
 *   <li>CLIENTE: banca en línea (tabla usuario_cliente, BCrypt). Solo sus cuentas.</li>
 * </ul>
 *
 * @author carlo
 */
public enum Rol {
    CAJERO,
    CLIENTE;

    /** CAJERO o CLIENTE (sin importar mayúsculas); null si no es ninguno. */
    public static Rol de(String texto) {
        if (texto == null) {
            return null;
        }
        for (Rol rol : values()) {
            if (rol.name().equalsIgnoreCase(texto.trim())) {
                return rol;
            }
        }
        return null;
    }
}
