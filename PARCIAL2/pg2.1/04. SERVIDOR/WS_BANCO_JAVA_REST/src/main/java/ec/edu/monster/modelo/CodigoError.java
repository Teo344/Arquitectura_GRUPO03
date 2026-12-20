package ec.edu.monster.modelo;

/**
 * Códigos de error del core bancario, con el código HTTP con que se responden.
 *
 * @author carlo
 */
public enum CodigoError {

    API_001("API-001", "Clave de API ausente o inválida", 401),
    DATA_001("DATA-001", "Datos incompletos o con formato inválido", 400),
    CLI_001("CLI-001", "La cédula no corresponde a un cliente del banco", 404),
    CRE_001("CRE-001", "El cliente no es sujeto de crédito", 409),
    CRE_002("CRE-002", "El monto supera el crédito máximo aprobado", 409),
    CRE_003("CRE-003", "El plazo debe estar entre 3 y 18 meses", 400),
    CRE_004("CRE-004", "El crédito no existe", 404),
    CRE_005("CRE-005", "La referencia ya se usó en otro crédito", 409),
    CRE_006("CRE-006", "El crédito no está activo y no se puede anular", 409),
    CRE_007("CRE-007", "La cuota no existe o ya está pagada", 409),
    CRE_008("CRE-008", "Las cuotas se pagan en orden", 409),
    MOV_001("MOV-001", "El importe debe ser mayor que cero y tener como máximo dos decimales", 400),
    CTA_001("CTA-001", "La cuenta no existe o no pertenece al cliente", 404),
    CTA_002("CTA-002", "Saldo insuficiente en la cuenta", 409),
    QR_001("QR-001", "El cobro QR no existe", 404),
    QR_002("QR-002", "El cobro QR está vencido", 409),
    QR_003("QR-003", "El cobro QR ya fue pagado o anulado", 409),
    QR_004("QR-004", "La referencia o la clave de idempotencia ya se usaron con otros datos", 409),
    QR_005("QR-005", "La cuenta de origen es la misma cuenta que recibe el cobro", 400),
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
