package ec.edu.monster.service;

/**
 * Una regla de negocio del módulo de pagos QR no se cumple (QR inexistente, inactivo o
 * expirado, cuenta ajena, saldo insuficiente, monedas distintas...). El mensaje está escrito
 * para el usuario y se muestra tal cual; los demás errores se registran en el log y la pantalla
 * solo dice "No se pudo completar el pago". Dueña: Persona C.
 */
public class PagoRechazadoException extends RuntimeException {

    public PagoRechazadoException(String mensaje) {
        super(mensaje);
    }
}
