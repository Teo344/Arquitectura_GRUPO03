package ec.edu.monster.vista;

import java.math.BigDecimal;

/**
 * Cuerpo JSON de POST /api/pagos. tokenQR se llama igual que en SOAP (el contenido del QR o solo
 * el UUID). claveIdempotencia: UUID que genera el cliente y reutiliza si reintenta.
 *
 * @author carlo
 */
public class SolicitudPagoQRDto {

    public String tokenQR;
    public String cuentaOrigen;
    public BigDecimal importe;
    public String claveIdempotencia;
}
