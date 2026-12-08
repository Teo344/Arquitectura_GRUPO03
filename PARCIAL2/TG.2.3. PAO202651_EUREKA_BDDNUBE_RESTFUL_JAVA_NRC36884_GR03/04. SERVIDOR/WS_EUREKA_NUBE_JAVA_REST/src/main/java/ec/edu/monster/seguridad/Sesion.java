package ec.edu.monster.seguridad;

import ec.edu.monster.modelo.Rol;

/**
 * Datos del usuario autenticado que acompañan a un token.
 * <ul>
 *   <li>CAJERO: el empleado de ventanilla; logId es la fila de logsession donde se registra la
 *       salida (RQF-002). codigoCliente es null.</li>
 *   <li>CLIENTE: codigoCliente es su chr_cliecodigo; codigoEmpleado es "9999" (Internet), que
 *       queda como empleado de sus movimientos; logId es 0 (logsession es solo de empleados).</li>
 * </ul>
 *
 * @author carlo
 */
public record Sesion(String codigoEmpleado, String usuario, String nombre, String codigoSucursal,
        String sucursal, int logId, Rol rol, String codigoCliente) {

    /** Empleado "Internet" que registra las operaciones de la banca en línea. */
    public static final String EMPLEADO_INTERNET = "9999";

    public boolean esCajero() {
        return rol == Rol.CAJERO;
    }

    public boolean esCliente() {
        return rol == Rol.CLIENTE;
    }
}
