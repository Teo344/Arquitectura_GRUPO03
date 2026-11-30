package ec.edu.monster.integration;

/**
 * El proveedor no conoce la moneda pedida (Frankfurter responde 422, caso API04).
 * El mensaje se puede mostrar al usuario.
 */
public class MonedaNoAdmitidaException extends RuntimeException {

    public MonedaNoAdmitidaException(String moneda) {
        super("La moneda " + moneda + " no es admitida por el servicio de tasas de cambio.");
    }
}
