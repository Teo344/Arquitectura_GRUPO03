package ec.edu.monster.vista;

/**
 * Cuerpo de POST /cobros-qr/{token}/pagos: quién paga, desde qué cuenta, y la
 * clave de idempotencia que genera el cliente (la misma en cada reintento).
 *
 * @author Mateo Criollo
 */
public class PagoQrDto {

    public String cedula;
    public String cuenta;
    public String claveIdempotencia;
}
