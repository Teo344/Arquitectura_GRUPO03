package ec.edu.monster.vista;

/**
 * Cuerpo JSON de POST /api/pagos/validar: el texto leído del QR (EUREKABANK|PAY|&lt;uuid&gt;) o
 * solo el UUID.
 *
 * @author carlo
 */
public class SolicitudValidarQRDto {

    public String contenido;
}
