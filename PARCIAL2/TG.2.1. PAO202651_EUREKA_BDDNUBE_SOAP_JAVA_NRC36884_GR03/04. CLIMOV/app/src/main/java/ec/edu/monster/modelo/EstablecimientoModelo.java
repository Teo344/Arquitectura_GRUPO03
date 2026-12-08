package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.util.List;

/**
 * Comercio que cobra con QR (RF-13, RF-15, RF-19). codigos: sus QR; cobros y totalCobrado solo
 * llegan en los cobros recibidos.
 */
public class EstablecimientoModelo {

    private final long id;
    private final String nombre;
    private final String ruc;
    private final String direccion;
    private final String telefono;
    private final String correo;
    private final String cuentaReceptora;
    private final String moneda;
    private final String estado;
    private final List<CodigoQRModelo> codigos;
    private final Integer cobros;
    private final BigDecimal totalCobrado;

    public EstablecimientoModelo(long id, String nombre, String ruc, String direccion, String telefono,
            String correo, String cuentaReceptora, String moneda, String estado,
            List<CodigoQRModelo> codigos, Integer cobros, BigDecimal totalCobrado) {
        this.id = id;
        this.nombre = nombre;
        this.ruc = ruc;
        this.direccion = direccion;
        this.telefono = telefono;
        this.correo = correo;
        this.cuentaReceptora = cuentaReceptora;
        this.moneda = moneda;
        this.estado = estado;
        this.codigos = codigos;
        this.cobros = cobros;
        this.totalCobrado = totalCobrado;
    }

    public long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getRuc() {
        return ruc;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public String getCuentaReceptora() {
        return cuentaReceptora;
    }

    public String getMoneda() {
        return moneda;
    }

    public String getEstado() {
        return estado;
    }

    public List<CodigoQRModelo> getCodigos() {
        return codigos;
    }

    public Integer getCobros() {
        return cobros;
    }

    public BigDecimal getTotalCobrado() {
        return totalCobrado;
    }
}
