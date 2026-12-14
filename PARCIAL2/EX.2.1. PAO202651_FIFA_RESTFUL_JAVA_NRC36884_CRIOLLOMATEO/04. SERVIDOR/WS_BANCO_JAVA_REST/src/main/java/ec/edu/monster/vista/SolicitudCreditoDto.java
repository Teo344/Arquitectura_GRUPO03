package ec.edu.monster.vista;

import java.math.BigDecimal;

/**
 * Cuerpo de POST /creditos. referencia = número de factura de TicketPremium.
 *
 * @author Mateo Criollo
 */
public class SolicitudCreditoDto {

    public String cedula;
    public BigDecimal monto;
    public int plazoMeses;
    public String referencia;
}
