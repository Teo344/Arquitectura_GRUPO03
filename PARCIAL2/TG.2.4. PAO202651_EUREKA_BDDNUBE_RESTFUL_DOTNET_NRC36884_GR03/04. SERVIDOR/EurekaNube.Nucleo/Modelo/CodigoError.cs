namespace EurekaNube.Nucleo.Modelo;

/// <summary>
/// Códigos de error del contrato (sección 4.3 del README del grupo). Viajan en el detalle
/// ErrorServicio del SOAP Fault (TG.2.2) o en el JSON de error (TG.2.4).
/// </summary>
public sealed class CodigoError
{
    public static readonly CodigoError Auth001 = new("AUTH-001", "Usuario o contraseña incorrectos");
    public static readonly CodigoError Auth002 = new("AUTH-002", "El usuario no se encuentra activo");
    public static readonly CodigoError Auth003 = new("AUTH-003", "Sesión inválida o expirada; inicie sesión nuevamente");
    public static readonly CodigoError Auth004 = new("AUTH-004", "Demasiados intentos fallidos; espere 5 minutos");
    public static readonly CodigoError Auth005 = new("AUTH-005", "El rol del usuario no permite esta operación");
    public static readonly CodigoError Data001 = new("DATA-001", "Datos incompletos o con formato inválido");
    public static readonly CodigoError Cta001 = new("CTA-001", "La cuenta no existe");
    public static readonly CodigoError Cta002 = new("CTA-002", "La cuenta no se encuentra activa");
    public static readonly CodigoError Mov001 = new("MOV-001", "El importe debe ser mayor que cero y tener como máximo dos decimales");
    public static readonly CodigoError Mov002 = new("MOV-002", "Saldo insuficiente para realizar la operación");
    public static readonly CodigoError Mov003 = new("MOV-003", "La cuenta de destino debe ser diferente de la cuenta de origen");
    public static readonly CodigoError Mov004 = new("MOV-004", "Las cuentas deben tener la misma moneda");
    public static readonly CodigoError Cnv001 = new("CNV-001", "Moneda no admitida o mal escrita");
    public static readonly CodigoError Ext001 = new("EXT-001", "El servicio externo de tasas de cambio no está disponible");
    public static readonly CodigoError Ext002 = new("EXT-002", "El servicio de rutas no está disponible");
    public static readonly CodigoError Age001 = new("AGE-001", "La agencia no existe o no está activa");
    public static readonly CodigoError Qr001 = new("QR-001", "Código QR inválido o inexistente");
    public static readonly CodigoError Qr002 = new("QR-002", "El cobro expiró");
    public static readonly CodigoError Qr003 = new("QR-003", "El comercio no está activo");
    public static readonly CodigoError Qr004 = new("QR-004", "El cobro ya fue pagado o cancelado");
    public static readonly CodigoError Cli001 = new("CLI-001", "Datos del cliente inválidos (cédula, correo o teléfono)");
    public static readonly CodigoError Cli002 = new("CLI-002", "Ya existe un cliente con esa cédula o un usuario con ese nombre");
    public static readonly CodigoError Sys001 = new("SYS-001", "No se pudo completar la operación; servicio o base de datos no disponible");

    public string Codigo { get; }
    public string Mensaje { get; }

    private CodigoError(string codigo, string mensaje)
    {
        Codigo = codigo;
        Mensaje = mensaje;
    }

    public override string ToString() => Codigo;
}
