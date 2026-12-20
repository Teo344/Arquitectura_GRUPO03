package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Un boleto de la factura: asiento, partido y quién se sienta.
 *
 * @author Antonio Revilla
 */
public class DetalleFacturaModelo {

    private final String codAsiento;
    private final String codPartido;
    private final String partido;
    private final String fechaPartido;
    private final String estadio;
    private final String localidad;
    private final String fila;
    private final int numero;
    private final BigDecimal precioUnitario;
    private final String asistente;
    private final String cedulaAsistente;

    public DetalleFacturaModelo(String codAsiento, String codPartido, String partido, String fechaPartido,
            String estadio, String localidad, String fila, int numero, BigDecimal precioUnitario, String asistente,
            String cedulaAsistente) {
        this.codAsiento = codAsiento;
        this.codPartido = codPartido;
        this.partido = partido;
        this.fechaPartido = fechaPartido;
        this.estadio = estadio;
        this.localidad = localidad;
        this.fila = fila;
        this.numero = numero;
        this.precioUnitario = precioUnitario;
        this.asistente = asistente;
        this.cedulaAsistente = cedulaAsistente;
    }

    public String getCodAsiento() {
        return codAsiento;
    }

    public String getCodPartido() {
        return codPartido;
    }

    public String getPartido() {
        return partido;
    }

    public String getFechaPartido() {
        return fechaPartido;
    }

    public String getEstadio() {
        return estadio;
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

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public String getAsistente() {
        return asistente;
    }

    public String getCedulaAsistente() {
        return cedulaAsistente;
    }
}
