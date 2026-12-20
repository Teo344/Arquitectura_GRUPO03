package ec.edu.monster.modelo;

/**
 * Códigos de error de TicketPremium, con el código HTTP con que se responden. Los errores de negocio
 * de la Federación y del Banco se reenvían con su propio código (ver integracion/ExcepcionRemota).
 *
 * @author carlo
 */
public enum CodigoError {

    AUTH_001("AUTH-001", "Usuario o contraseña incorrectos", 401),
    AUTH_002("AUTH-002", "El usuario está inactivo; comuníquese con TicketPremium", 403),
    AUTH_003("AUTH-003", "Sesión ausente, inválida o vencida", 401),
    AUTH_005("AUTH-005", "No tiene permiso para esta operación", 403),
    DATA_001("DATA-001", "Datos incompletos o con formato inválido", 400),
    REC_001("REC-001", "El registro no existe", 404),
    REC_002("REC-002", "Ya existe un registro con ese código", 409),
    REC_003("REC-003", "El registro tiene datos que dependen de él y no se puede eliminar", 409),
    REC_004("REC-004", "El registro relacionado no existe", 404),
    CLI_001("CLI-001", "El cliente no existe", 404),
    CLI_002("CLI-002", "Ya existe un cliente con esa cédula o correo", 409),
    PAR_001("PAR-001", "El partido no existe o no está a la venta", 404),
    PAR_002("PAR-002", "El partido ya comenzó o ya se jugó", 409),
    ASI_001("ASI-001", "El asiento no existe", 404),
    ASI_002("ASI-002", "El asiento no está disponible", 409),
    ASI_003("ASI-003", "El asiento no está en su carrito", 409),
    CAR_001("CAR-001", "El carrito está vacío", 400),
    CAR_002("CAR-002", "El carrito llegó al máximo de asientos", 409),
    CAR_003("CAR-003", "El carrito cambió mientras se facturaba; revíselo e intente de nuevo", 409),
    FAC_001("FAC-001", "La factura no existe", 404),
    FAC_002("FAC-002", "Forma de pago inválida: EFECTIVO, CREDITO o QR", 400),
    FAC_003("FAC-003", "Cada ocupante debe corresponder a un asiento del carrito, con nombre y cédula válidos", 400),
    FAC_004("FAC-004", "La factura no se pagó con crédito directo", 404),
    FAC_005("FAC-005", "El cobro QR no corresponde a una factura pendiente", 404),
    FAC_006("FAC-006", "El plazo del crédito debe estar entre 3 y 18 meses", 400),
    FAC_007("FAC-007", "Una persona no puede ocupar dos asientos a la vez", 409),
    FAC_008("FAC-008", "La factura no está pendiente de pago con QR", 409),
    CNV_001("CNV-001", "Moneda no admitida", 400),
    EST_001("EST-001", "El estadio no tiene ubicación registrada", 404),
    INT_001("INT-001", "La Federación (FIFA) no está disponible", 503),
    INT_002("INT-002", "El Banco no está disponible", 503),
    EXT_001("EXT-001", "El servicio de tasas de cambio no está disponible", 503),
    EXT_004("EXT-004", "No se pudo calcular la ruta hasta el estadio con OSRM", 503),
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
