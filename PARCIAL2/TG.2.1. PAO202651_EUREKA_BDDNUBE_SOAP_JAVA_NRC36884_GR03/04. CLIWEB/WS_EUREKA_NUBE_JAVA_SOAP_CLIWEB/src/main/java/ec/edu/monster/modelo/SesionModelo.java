package ec.edu.monster.modelo;

import java.time.Instant;

/**
 * Sesión activa (RF-01). El token solo lo usa la capa de servicio para la cabecera SOAP; la vista
 * nunca lo muestra. rol: CAJERO (ventanilla) o CLIENTE (banca en línea); el menú depende de él.
 * codigoCliente solo existe para un CLIENTE; codigoSucursal y sucursal, solo para un CAJERO.
 */
public class SesionModelo {

    public static final String CAJERO = "CAJERO";
    public static final String CLIENTE = "CLIENTE";

    private final String token;
    private final Instant expiraEn;
    private final String codigoEmpleado;
    private final String nombreEmpleado;
    private final String codigoSucursal;
    private final String sucursal;
    private final String rol;
    private final String codigoCliente;

    public SesionModelo(String token, Instant expiraEn, String codigoEmpleado, String nombreEmpleado,
            String codigoSucursal, String sucursal, String rol, String codigoCliente) {
        this.token = token;
        this.expiraEn = expiraEn;
        this.codigoEmpleado = codigoEmpleado;
        this.nombreEmpleado = nombreEmpleado;
        this.codigoSucursal = codigoSucursal;
        this.sucursal = sucursal;
        this.rol = rol;
        this.codigoCliente = codigoCliente;
    }

    public String getToken() {
        return token;
    }

    public Instant getExpiraEn() {
        return expiraEn;
    }

    public String getCodigoEmpleado() {
        return codigoEmpleado;
    }

    public String getNombreEmpleado() {
        return nombreEmpleado;
    }

    public String getCodigoSucursal() {
        return codigoSucursal;
    }

    public String getSucursal() {
        return sucursal;
    }

    public String getRol() {
        return rol;
    }

    public String getCodigoCliente() {
        return codigoCliente;
    }

    public boolean isCajero() {
        return CAJERO.equals(rol);
    }

    public boolean isCliente() {
        return CLIENTE.equals(rol);
    }
}
