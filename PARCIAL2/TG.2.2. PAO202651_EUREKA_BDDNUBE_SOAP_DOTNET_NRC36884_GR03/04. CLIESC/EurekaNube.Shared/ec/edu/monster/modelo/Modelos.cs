namespace ec.edu.monster.modelo;

/// <summary>
/// Error que devuelve el servidor en el detalle ErrorServicio del SOAP Fault (código y mensaje), o un
/// error de comunicación (sin código).
/// </summary>
public sealed class ErrorServicioModelo : Exception
{
    private const string SesionInvalida = "AUTH-003";

    public string? Codigo { get; }

    /// <summary>true si no llegó respuesta del servidor (caída de red o tiempo agotado).</summary>
    public bool EsComunicacion { get; }

    public ErrorServicioModelo(string? codigo, string mensaje, bool esComunicacion = false) : base(mensaje)
    {
        Codigo = codigo;
        EsComunicacion = esComunicacion;
    }

    /// <summary>El token ya no es válido: el cliente debe volver al inicio de sesión.</summary>
    public bool RequiereNuevoLogin => Codigo == SesionInvalida;
}

/// <summary>Tipo de usuario del selector de inicio de sesión (RF-01).</summary>
public enum TipoUsuario
{
    Empleado,
    Cliente
}

/// <summary>
/// Sesión activa (RF-01). El token solo lo usa la capa de servicio para la cabecera SOAP; la vista
/// nunca lo muestra. Rol: ADMINISTRADOR, CAJERO o CLIENTE; el menú depende de él, pero el permiso real
/// lo comprueba el servidor (AUTH-005).
/// </summary>
public sealed class SesionModelo(string token, DateTimeOffset expiraEn, string rol, string? codigoCliente,
    string? codigoEmpleado, string? nombre, string? codigoSucursal, string? sucursal)
{
    public string Token { get; } = token;
    public DateTimeOffset ExpiraEn { get; } = expiraEn;
    public string Rol { get; } = rol;
    public string? CodigoCliente { get; } = codigoCliente;
    public string? CodigoEmpleado { get; } = codigoEmpleado;
    public string Nombre { get; } = nombre ?? "";
    public string? CodigoSucursal { get; } = codigoSucursal;
    public string? Sucursal { get; } = sucursal;

    public bool EsAdministrador => Rol == "ADMINISTRADOR";
    public bool EsCajero => Rol == "CAJERO";
    public bool EsCliente => Rol == "CLIENTE";

    public string RolVisible => Rol switch
    {
        "ADMINISTRADOR" => "Administrador",
        "CAJERO" => "Cajero",
        "CLIENTE" => "Cliente",
        _ => Rol
    };
}

/// <summary>Resultado de un depósito, retiro o transferencia (RF-05 a RF-07).</summary>
public sealed record ResultadoTransaccionModelo(string? Mensaje, decimal? NuevoSaldo, int? NumeroMovimiento,
    int? NumeroMovimientoDestino);

/// <summary>Cuentas del cliente y sus totales por moneda (RF-08).</summary>
public sealed record MisCuentasModelo(IReadOnlyList<CuentaDto> Cuentas, IReadOnlyList<TotalMonedaDto> Totales);

/// <summary>Saldos del cliente en otra moneda (RF-10). Advertencia: tasa anterior o servicio caído.</summary>
public sealed record SaldosConvertidosModelo(string MonedaDestino, IReadOnlyList<SaldoConvertidoDto> Saldos,
    decimal? Total, string? Advertencia);

/// <summary>Agencia más conveniente (RF-13) y la comparación de todas, ordenada por duración.</summary>
public sealed record AgenciaConvenienteModelo(RecomendacionDto Recomendacion, IReadOnlyList<AgenciaDistanciaDto> Comparacion,
    string? Advertencia);

/// <summary>Un punto conocido de Quito para el origen de la ruta (el escritorio no tiene GPS).</summary>
public sealed record PuntoConocido(string Nombre, decimal Latitud, decimal Longitud)
{
    /// <summary>Los mismos puntos que ofrece la consola.</summary>
    public static readonly IReadOnlyList<PuntoConocido> Quito =
    [
        new("Parque La Carolina", -0.1807m, -78.4844m),
        new("Plaza Grande (Centro Histórico)", -0.2201m, -78.5121m),
        new("Universidad de las Fuerzas Armadas ESPE (Sangolquí)", -0.3127m, -78.4452m),
        new("Terminal Quitumbe", -0.2950m, -78.5550m),
        new("Aeropuerto Mariscal Sucre (Tababela)", -0.1292m, -78.3575m)
    ];
}

/// <summary>Monedas que se ofrecen en las listas de conversión (el servidor acepta cualquier ISO de 3 letras).</summary>
public static class MonedasConocidas
{
    public static readonly IReadOnlyList<string> Lista = ["USD", "EUR", "PEN", "COP", "GBP", "JPY", "MXN", "BRL", "CHF", "CAD"];
}
