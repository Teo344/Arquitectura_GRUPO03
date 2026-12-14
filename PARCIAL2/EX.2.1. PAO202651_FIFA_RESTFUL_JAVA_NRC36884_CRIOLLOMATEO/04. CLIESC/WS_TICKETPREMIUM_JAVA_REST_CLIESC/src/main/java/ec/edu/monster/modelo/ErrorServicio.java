package ec.edu.monster.modelo;

/**
 * Error que devuelve TicketPremium en application/problem+json (codigo y
 * detail), o una falla de comunicación con el servidor (sin codigo).
 *
 * @author Mateo Criollo
 */
public class ErrorServicio extends RuntimeException {

    private final String codigo;

    public ErrorServicio(String codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }

    public ErrorServicio(String mensaje, Throwable causa) {
        super(mensaje, causa);
        this.codigo = null;
    }

    public String getCodigo() {
        return codigo;
    }

    /** AUTH-003: el token venció y hay que volver a iniciar sesión. */
    public boolean requiereNuevoLogin() {
        return "AUTH-003".equals(codigo);
    }

    /** Mensaje para el usuario con el código de error cuando el servidor lo envía. */
    public String mensajeCompleto() {
        return codigo == null ? getMessage() : getMessage() + " (" + codigo + ")";
    }
}
