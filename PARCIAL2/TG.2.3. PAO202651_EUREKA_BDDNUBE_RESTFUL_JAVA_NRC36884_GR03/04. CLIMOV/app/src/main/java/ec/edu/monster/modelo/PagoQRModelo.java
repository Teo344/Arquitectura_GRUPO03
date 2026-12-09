package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Datos del pago con QR que ingresa el cliente (RF-16). La claveIdempotencia se genera una sola vez
 * al pedir la confirmación y se reutiliza en los reintentos: el servidor no cobra dos veces.
 */
public class PagoQRModelo {

    private final String contenidoQR;
    private final EstablecimientoModelo establecimiento;
    private final String cuentaOrigen;
    private final BigDecimal importe;
    private final String claveIdempotencia;

    public PagoQRModelo(String contenidoQR, EstablecimientoModelo establecimiento, String cuentaOrigen,
            BigDecimal importe, String claveIdempotencia) {
        this.contenidoQR = contenidoQR;
        this.establecimiento = establecimiento;
        this.cuentaOrigen = cuentaOrigen;
        this.importe = importe;
        this.claveIdempotencia = claveIdempotencia;
    }

    public String getContenidoQR() {
        return contenidoQR;
    }

    public EstablecimientoModelo getEstablecimiento() {
        return establecimiento;
    }

    public String getCuentaOrigen() {
        return cuentaOrigen;
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public String getClaveIdempotencia() {
        return claveIdempotencia;
    }
}
