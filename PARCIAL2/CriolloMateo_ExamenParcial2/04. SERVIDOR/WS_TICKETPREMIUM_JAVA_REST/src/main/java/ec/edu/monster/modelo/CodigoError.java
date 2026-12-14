package ec.edu.monster.modelo;

/**
 * Códigos de error de TicketPremium. Cada uno lleva el estado HTTP con el que
 * se responde. Los del Core bancario (CLI, CRE, CTA, QR) y de la Federación
 * (LOC, ASI-001/002 de la venta) llegan con el mismo código para que el
 * cliente muestre el motivo real.
 *
 * @author Mateo Criollo
 */
public enum CodigoError {

    AUTH_001("AUTH-001", 401, "Usuario o clave incorrectos"),
    AUTH_003("AUTH-003", 401, "Sesión ausente, inválida o vencida; inicie sesión otra vez"),
    AUTH_005("AUTH-005", 403, "No tiene permiso para esta operación"),
    DATA_001("DATA-001", 400, "Datos incompletos o con formato inválido"),
    REG_001("REG-001", 404, "El registro no existe"),
    REG_002("REG-002", 409, "Ya existe un registro con ese código"),
    REG_003("REG-003", 409, "No se puede eliminar: el registro está en uso"),
    REG_004("REG-004", 400, "El registro hace referencia a otro que no existe"),
    PAR_001("PAR-001", 404, "El partido no existe"),
    ASI_001("ASI-001", 404, "Uno o más asientos no existen"),
    ASI_002("ASI-002", 409, "Uno o más asientos ya no están disponibles"),
    ASI_003("ASI-003", 409, "La reserva de uno o más asientos venció o no es suya; vuelva a reservarlos"),
    FAC_001("FAC-001", 404, "La factura no existe"),
    FAC_002("FAC-002", 409, "La factura no está pendiente de pago"),
    FAC_003("FAC-003", 400, "El pago a crédito necesita un plazo entre 3 y 18 meses"),
    FAC_004("FAC-004", 409, "El código QR de la factura venció; la factura quedó anulada"),
    MON_001("MON-001", 400, "Moneda no admitida"),
    // Errores que vienen de la Federación
    LOC_001("LOC-001", 404, "La localidad no existe"),
    LOC_002("LOC-002", 409, "La localidad no tiene disponibilidad suficiente"),
    // Errores que vienen del Core bancario
    CLI_001("CLI-001", 404, "No existe un cliente activo en el banco con esa cédula"),
    CRE_001("CRE-001", 409, "El cliente no es sujeto de crédito"),
    CRE_002("CRE-002", 409, "El valor de la compra supera el monto máximo de crédito"),
    CRE_003("CRE-003", 400, "El plazo debe estar entre 3 y 18 meses"),
    CTA_001("CTA-001", 404, "La cuenta no existe o no pertenece al cliente"),
    CTA_002("CTA-002", 409, "Saldo insuficiente en la cuenta"),
    QR_002("QR-002", 409, "El código QR ya fue pagado"),
    QR_003("QR-003", 409, "El código QR venció"),
    EXT_001("EXT-001", 502, "Un servicio externo (Federación, banco o tasas) no respondió"),
    SYS_001("SYS-001", 503, "No se pudo completar la operación; base de datos no disponible");

    private final String codigo;
    private final int estadoHttp;
    private final String mensaje;

    CodigoError(String codigo, int estadoHttp, String mensaje) {
        this.codigo = codigo;
        this.estadoHttp = estadoHttp;
        this.mensaje = mensaje;
    }

    /**
     * El código equivalente a uno que respondió otro sistema; null si es un
     * error interno de ese sistema (clave de API, base caída), que el cliente
     * no puede corregir y se informa como EXT-001.
     */
    public static CodigoError delRemoto(String codigo) {
        if (codigo == null || codigo.startsWith("AUTH") || codigo.startsWith("SYS") || codigo.startsWith("PAR")) {
            return null;
        }
        for (CodigoError c : values()) {
            if (c.codigo.equals(codigo)) {
                return c;
            }
        }
        return null;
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
