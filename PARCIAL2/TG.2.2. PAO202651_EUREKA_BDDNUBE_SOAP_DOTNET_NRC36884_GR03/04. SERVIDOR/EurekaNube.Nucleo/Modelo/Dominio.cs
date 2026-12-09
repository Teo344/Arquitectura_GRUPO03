namespace EurekaNube.Nucleo.Modelo;

/// <summary>Los tres roles del sistema (sección 2 del README del grupo).</summary>
public enum Rol
{
    ADMINISTRADOR,
    CAJERO,
    CLIENTE
}

/// <summary>Códigos de la tabla tipomovimiento que usa el sistema.</summary>
public static class TipoMovimiento
{
    public const string Deposito = "003";
    public const string Retiro = "004";
    public const string TransferenciaIngreso = "008";
    public const string TransferenciaSalida = "009";
    public const string PagoQr = "011";
    public const string CobroQr = "012";
}

/// <summary>Estados que usan las tablas.</summary>
public static class Estados
{
    public const string Activo = "ACTIVO";
    public const string Inactivo = "INACTIVO";
    public const string AgenciaActiva = "ACTIVA";
    public const string Pendiente = "PENDIENTE";
    public const string Pagado = "PAGADO";
    public const string Cancelado = "CANCELADO";
    public const string Expirado = "EXPIRADO";
    public const string Completado = "COMPLETADO";
}

/// <summary>Monedas: código de la tabla moneda ↔ código ISO que ven los clientes.</summary>
public static class Monedas
{
    public static string Iso(string codigoMoneda) => codigoMoneda switch
    {
        "01" => "PEN",
        "02" => "USD",
        _ => codigoMoneda
    };
}

/// <summary>Hora del sistema. RDS y el servidor usan la hora de Ecuador ("SA Pacific Standard Time").</summary>
public static class Reloj
{
    public static DateTime Ahora => DateTime.Now;
}
