namespace ec.edu.monster.modelo;

/// <summary>
/// Error que devuelve el servidor en el detalle ErrorServicio del SOAP Fault (código y mensaje), o
/// un error de comunicación (sin código).
/// </summary>
public class ErrorServicioModelo(string? codigo, string mensaje) : Exception(mensaje)
{
    private const string SesionInvalida = "AUTH-003";

    public string? Codigo { get; } = codigo;

    public bool RequiereNuevoLogin => Codigo == SesionInvalida;
}

/// <summary>
/// Sesión activa (RF-01). El token solo lo usa la capa de servicio para la cabecera SOAP; la vista
/// nunca lo muestra. Rol: ADMINISTRADOR, CAJERO o CLIENTE; el menú depende de él.
/// </summary>
public class SesionModelo(string token, DateTimeOffset expiraEn, string rol, string? codigoCliente,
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
}

/// <summary>Tipo de usuario del selector de inicio de sesión.</summary>
public enum TipoUsuario
{
    Empleado,
    Cliente
}

/// <summary>Un punto conocido de Quito para el origen de la ruta (la consola no tiene GPS).</summary>
public sealed record PuntoConocido(string Nombre, decimal Latitud, decimal Longitud);
