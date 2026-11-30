package ec.edu.monster.service;

/**
 * Operación rechazada por una regla de negocio (saldo insuficiente, cuenta inactiva...). Es la
 * única excepción cuyo mensaje se muestra tal cual al usuario; cualquier otra se registra en el
 * log y se muestra como SYS-001. Al lanzarse dentro de JpaUtil.enTransaccion provoca rollback.
 */
public class OperacionRechazadaException extends RuntimeException {

    private final CodigoError error;

    public OperacionRechazadaException(CodigoError error) {
        super(error.getMensaje());
        this.error = error;
    }

    public CodigoError getError() {
        return error;
    }

    public String getCodigo() {
        return error.getCodigo();
    }

    /** "Saldo insuficiente para realizar la operación (MOV-002)" */
    public String mensajeParaUsuario() {
        return getMessage() + " (" + getCodigo() + ")";
    }
}
