package ec.edu.monster.servicios;

import ec.edu.monster.modelo.CodigoError;
import java.util.List;

/**
 * Excepción de negocio. MapeadorExcepciones la convierte en la respuesta HTTP de su código, con
 * {@link ErrorServicio} como cuerpo. No es verificada para poder lanzarla desde las lambdas de
 * {@link Transaccion}.
 *
 * @author carlo
 */
public class ExcepcionServicio extends RuntimeException {

    /** Cuerpo JSON de toda respuesta de error: {estado, codigo, mensaje, detalles}. */
    public static class ErrorServicio {

        public String estado = "ERROR";
        public String codigo;
        public String mensaje;
        public List<String> detalles;

        public ErrorServicio(String codigo, String mensaje, List<String> detalles) {
            this.codigo = codigo;
            this.mensaje = mensaje;
            this.detalles = detalles;
        }
    }

    private final String codigo;
    private final int estadoHttp;
    private final transient List<String> detalles;

    public ExcepcionServicio(CodigoError error) {
        this(error, null);
    }

    public ExcepcionServicio(CodigoError error, List<String> detalles) {
        this(error.getCodigo(), error.getMensaje(), error.getEstadoHttp(), detalles);
    }

    protected ExcepcionServicio(String codigo, String mensaje, int estadoHttp, List<String> detalles) {
        super(mensaje);
        this.codigo = codigo;
        this.estadoHttp = estadoHttp;
        this.detalles = detalles;
    }

    public String getCodigo() {
        return codigo;
    }

    public int getEstadoHttp() {
        return estadoHttp;
    }

    public boolean es(CodigoError error) {
        return error.getCodigo().equals(codigo);
    }

    public ErrorServicio getErrorServicio() {
        return new ErrorServicio(codigo, getMessage(), detalles);
    }
}
