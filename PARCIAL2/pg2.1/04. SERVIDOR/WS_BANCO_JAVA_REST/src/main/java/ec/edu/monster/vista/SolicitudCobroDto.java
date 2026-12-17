package ec.edu.monster.vista;

import java.math.BigDecimal;

/**
 * Cuerpo para crear un cobro QR.
 *
 * @author carlo
 */
public class SolicitudCobroDto {

    public String cuentaDestino;
    public BigDecimal importe;
    public String concepto;
    public String referencia;
    public Integer minutosVigencia;
}
