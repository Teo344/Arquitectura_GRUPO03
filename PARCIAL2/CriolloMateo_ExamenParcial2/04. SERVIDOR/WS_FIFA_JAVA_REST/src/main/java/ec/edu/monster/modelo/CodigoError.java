package ec.edu.monster.modelo;

/**
 * Códigos de error de la Federación. Cada uno lleva el estado HTTP con el que
 * se responde: 400 datos inválidos, 401 sin clave de API, 404 no existe, 409
 * no hay disponibilidad y 503 la base de datos no responde.
 *
 * @author Mateo Criollo
 */
public enum CodigoError {

    AUTH_004("AUTH-004", 401, "Clave de API ausente o inválida"),
    DATA_001("DATA-001", 400, "Datos incompletos o con formato inválido"),
    PAR_001("PAR-001", 404, "El partido no existe"),
    LOC_001("LOC-001", 404, "La localidad no existe"),
    LOC_002("LOC-002", 409, "La localidad no tiene disponibilidad suficiente"),
    ASI_001("ASI-001", 404, "Uno o más asientos no existen o no pertenecen a la localidad"),
    ASI_002("ASI-002", 409, "Uno o más asientos ya fueron vendidos"),
    SYS_001("SYS-001", 503, "No se pudo completar la operación; base de datos no disponible");

    private final String codigo;
    private final int estadoHttp;
    private final String mensaje;

    CodigoError(String codigo, int estadoHttp, String mensaje) {
        this.codigo = codigo;
        this.estadoHttp = estadoHttp;
        this.mensaje = mensaje;
    }

    public String getCodigo() {
        return codigo;
    }

    public int getEstadoHttp() {
        return estadoHttp;
    }

    public String getMensaje() {
        return mensaje;
    }
}
