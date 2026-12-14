package ec.edu.monster.vista;

import java.math.BigDecimal;

/**
 * Cuerpo de POST /cobros-qr (lo envía el comercio).
 *
 * @author Mateo Criollo
 */
public class SolicitudCobroQrDto {

    public String establecimiento;
    public String referencia;
    public BigDecimal monto;
}
