package ec.edu.monster.modelo;

/** Código QR de un comercio (RF-13). contenido: EUREKABANK|PAY|&lt;token&gt;; estado: ACTIVO o INACTIVO. */
public class CodigoQRModelo {

    private final long id;
    private final long idEstablecimiento;
    private final String token;
    private final String contenido;
    private final String estado;
    private final String fechaCreacion;
    private final String fechaExpiracion;
    private final boolean expirado;

    public CodigoQRModelo(long id, long idEstablecimiento, String token, String contenido, String estado,
            String fechaCreacion, String fechaExpiracion, boolean expirado) {
        this.id = id;
        this.idEstablecimiento = idEstablecimiento;
        this.token = token;
        this.contenido = contenido;
        this.estado = estado;
        this.fechaCreacion = fechaCreacion;
        this.fechaExpiracion = fechaExpiracion;
        this.expirado = expirado;
    }

    public long getId() {
        return id;
    }

    public long getIdEstablecimiento() {
        return idEstablecimiento;
    }

    public String getToken() {
        return token;
    }

    public String getContenido() {
        return contenido;
    }

    public String getEstado() {
        return estado;
    }

    public String getFechaCreacion() {
        return fechaCreacion;
    }

    public String getFechaExpiracion() {
        return fechaExpiracion;
    }

    public boolean isExpirado() {
        return expirado;
    }
}
