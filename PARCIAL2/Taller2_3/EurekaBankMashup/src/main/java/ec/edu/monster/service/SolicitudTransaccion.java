package ec.edu.monster.service;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Depósito o retiro ya validado que espera la confirmación del cliente. Vive en la sesión entre
 * "Continuar" y "Registrar"; al registrar se retira de la sesión, así un F5 o un doble clic no
 * repiten la operación.
 *
 * <p>Los getX() existen porque el EL de las JSP de Payara NO lee los componentes de un record
 * (${solicitud.tipo} falla con PropertyNotFoundException): necesita getters de JavaBean.
 */
public record SolicitudTransaccion(TipoTransaccion tipo, String cuenta, String moneda, BigDecimal importe)
        implements Serializable {

    public TipoTransaccion getTipo() {
        return tipo;
    }

    public String getCuenta() {
        return cuenta;
    }

    public String getMoneda() {
        return moneda;
    }

    public BigDecimal getImporte() {
        return importe;
    }
}
