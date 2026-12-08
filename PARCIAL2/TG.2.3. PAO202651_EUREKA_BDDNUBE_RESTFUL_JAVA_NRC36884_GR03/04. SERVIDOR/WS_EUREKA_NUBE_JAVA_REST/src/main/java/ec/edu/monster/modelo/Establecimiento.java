package ec.edu.monster.modelo;

/**
 * Comercio que cobra con código QR (tabla establecimientos, script 06). El dinero entra a
 * cuentaReceptora, una cuenta normal de EurekaBank cuyo titular es codigoClienteDuenio.
 *
 * @author carlo
 */
public record Establecimiento(long id, String nombre, String ruc, String direccion, String telefono,
        String correo, String cuentaReceptora, String codigoClienteDuenio, String monedaIso,
        String estado) {

    public boolean activo() {
        return Estado.esActivo(estado);
    }
}
