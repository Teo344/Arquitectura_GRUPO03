package ec.edu.monster.modelo;

/**
 * Asiento del plano del estadio. estado: LIBRE, RESERVADO o VENDIDO. reservadoPorMi: está en el
 * carrito de quien consulta. codigoFifa: su ubicación alrededor de la cancha (GENERAL_NORTE, TRIBUNA...).
 * Factura, cliente y asistente solo llegan en el plano del administrador.
 *
 * @author Antonio Revilla
 */
public class AsientoModelo {

    public static final String LIBRE = "LIBRE";
    public static final String RESERVADO = "RESERVADO";
    public static final String VENDIDO = "VENDIDO";

    private final String codigo;
    private final String codPartido;
    private final String codLocalidad;
    private final String codigoFifa;
    private final String localidad;
    private final String fila;
    private final int numero;
    private final String estado;
    private final boolean reservadoPorMi;
    private final String numFactura;
    private final String cedulaCliente;
    private final String cliente;
    private final String asistente;
    private final String cedulaAsistente;

    public AsientoModelo(String codigo, String codPartido, String codLocalidad, String codigoFifa, String localidad,
            String fila, int numero, String estado, boolean reservadoPorMi, String numFactura, String cedulaCliente,
            String cliente, String asistente, String cedulaAsistente) {
        this.codigo = codigo;
        this.codPartido = codPartido;
        this.codLocalidad = codLocalidad;
        this.codigoFifa = codigoFifa;
        this.localidad = localidad;
        this.fila = fila;
        this.numero = numero;
        this.estado = estado;
        this.reservadoPorMi = reservadoPorMi;
        this.numFactura = numFactura;
        this.cedulaCliente = cedulaCliente;
        this.cliente = cliente;
        this.asistente = asistente;
        this.cedulaAsistente = cedulaAsistente;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getCodPartido() {
        return codPartido;
    }

    public String getCodLocalidad() {
        return codLocalidad;
    }

    public String getCodigoFifa() {
        return codigoFifa;
    }

    public String getLocalidad() {
        return localidad;
    }

    public String getFila() {
        return fila;
    }

    public int getNumero() {
        return numero;
    }

    public String getEstado() {
        return estado;
    }

    public boolean isReservadoPorMi() {
        return reservadoPorMi;
    }

    public String getNumFactura() {
        return numFactura;
    }

    public String getCedulaCliente() {
        return cedulaCliente;
    }

    public String getCliente() {
        return cliente;
    }

    public String getAsistente() {
        return asistente;
    }

    public String getCedulaAsistente() {
        return cedulaAsistente;
    }

    public boolean isLibre() {
        return LIBRE.equals(estado);
    }

    public boolean isVendido() {
        return VENDIDO.equals(estado);
    }

    /** Reservado por otra persona (no está en mi carrito). */
    public boolean isOcupado() {
        return RESERVADO.equals(estado) && !reservadoPorMi;
    }

    /** A1, B12 */
    public String getEtiqueta() {
        return fila + numero;
    }
}
