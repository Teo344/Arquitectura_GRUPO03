package ec.edu.monster.modelo;

/**
 * Códigos de error del sistema de la Federación, con el código HTTP con que se responden.
 *
 * @author carlo
 */
public enum CodigoError {

    API_001("API-001", "Clave de API ausente o inválida", 401),
    DATA_001("DATA-001", "Datos incompletos o con formato inválido", 400),
    FIFA_001("FIFA-001", "El partido no existe", 404),
    FIFA_002("FIFA-002", "La localidad no existe", 404),
    FIFA_003("FIFA-003", "No hay disponibilidad suficiente en la localidad", 409),
    FIFA_004("FIFA-004", "La referencia ya se usó con otra cantidad", 409),
    FIFA_005("FIFA-005", "No hay una venta con esa referencia para reintegrar", 404),
    SYS_001("SYS-001", "No se pudo completar la operación; servicio o base de datos no disponible", 500);

    private final String codigo;
    private final String mensaje;
    private final int estadoHttp;

    CodigoError(String codigo, String mensaje, int estadoHttp) {
        this.codigo = codigo;
        this.mensaje = mensaje;
        this.estadoHttp = estadoHttp;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public int getEstadoHttp() {
        return estadoHttp;
    }
}
