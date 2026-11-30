package ec.edu.monster.service;

/**
 * Errores de negocio del núcleo bancario, con los mismos códigos del ERS de EurekaBank
 * (servidor TG.1.3). El código se muestra al usuario junto al mensaje: "Saldo insuficiente… (MOV-002)".
 */
public enum CodigoError {

    AUTH_001("AUTH-001", "Usuario o contraseña incorrectos"),
    AUTH_002("AUTH-002", "El usuario no se encuentra activo"),
    AUTH_004("AUTH-004", "Demasiados intentos fallidos; espere 5 minutos e intente de nuevo"),
    DATA_001("DATA-001", "Datos incompletos o con formato inválido"),
    CTA_001("CTA-001", "La cuenta no existe"),
    CTA_002("CTA-002", "La cuenta no se encuentra activa"),
    MOV_001("MOV-001", "El importe debe ser mayor que cero y tener como máximo dos decimales"),
    MOV_002("MOV-002", "Saldo insuficiente para realizar la operación"),
    SYS_001("SYS-001", "No se pudo completar la operación; intente más tarde");

    private final String codigo;
    private final String mensaje;

    CodigoError(String codigo, String mensaje) {
        this.codigo = codigo;
        this.mensaje = mensaje;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getMensaje() {
        return mensaje;
    }
}
