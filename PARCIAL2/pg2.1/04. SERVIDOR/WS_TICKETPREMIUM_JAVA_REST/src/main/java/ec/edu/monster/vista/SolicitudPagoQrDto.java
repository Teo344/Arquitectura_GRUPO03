package ec.edu.monster.vista;

/**
 * Pago de un cobro QR; repetir la misma claveIdempotencia (opcional) devuelve el mismo pago.
 *
 * @author carlo
 */
public class SolicitudPagoQrDto {

    public String cuentaOrigen;
    public String claveIdempotencia;
}
