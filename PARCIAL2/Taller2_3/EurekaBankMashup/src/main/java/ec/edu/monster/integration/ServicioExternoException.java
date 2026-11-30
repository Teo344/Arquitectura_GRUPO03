package ec.edu.monster.integration;

/**
 * El servicio externo no respondió: sin red, timeout, error 5xx o respuesta ilegible
 * (casos API05 e INT03). El mensaje se puede mostrar al usuario: no lleva trazas ni URLs.
 */
public class ServicioExternoException extends RuntimeException {

    public static final String MENSAJE = "El servicio externo de tasas de cambio no está disponible. "
            + "Intente nuevamente en unos minutos.";

    public ServicioExternoException() {
        super(MENSAJE);
    }

    public ServicioExternoException(Throwable causa) {
        super(MENSAJE, causa);
    }
}
