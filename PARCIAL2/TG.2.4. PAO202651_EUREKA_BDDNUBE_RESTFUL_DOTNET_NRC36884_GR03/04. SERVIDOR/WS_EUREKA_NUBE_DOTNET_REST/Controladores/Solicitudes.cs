using System.Globalization;
using EurekaNube.Nucleo.Modelo;

namespace WS_EUREKA_NUBE_DOTNET_REST.Controladores;

// Cuerpos JSON de las peticiones (sección 4.2 del README del grupo), con los mismos nombres que los
// parámetros SOAP. Todo es opcional aquí: el núcleo decide qué falta y con qué código responde.
// Los importes van como número JSON (12.50), no como texto.

/// <summary>tipo: EMPLEADO (administrador o cajero) o CLIENTE.</summary>
public sealed record SolicitudLogin(string? Tipo, string? Usuario, string? Clave, string? Equipo);

public sealed record SolicitudTransaccion(string? Cuenta, decimal? Importe);

public sealed record SolicitudTransferencia(string? CuentaOrigen, string? CuentaDestino, decimal? Importe);

/// <summary>estado: ACTIVO o INACTIVO.</summary>
public sealed record SolicitudEstado(string? Estado);

/// <summary>minutosVigencia de 1 a 60; sin él, 15.</summary>
public sealed record SolicitudCobro(decimal? Importe, string? Concepto, int? MinutosVigencia);

/// <summary>contenido: la URL leída del QR o solo el token.</summary>
public sealed record SolicitudConsultaCobro(string? Contenido);

/// <summary>Sin importe: se cobra el que guarda el servidor.</summary>
public sealed record SolicitudPago(string? TokenQR, string? CuentaOrigen, string? ClaveIdempotencia);

/// <summary>
/// Números de la ruta y de la query. Se reciben como texto porque el enlazador de ASP.NET acepta el
/// separador de miles: "1,5" se leería como 15. Vacío pasa como null (el núcleo decide si falta) y un
/// valor mal escrito responde DATA-001.
/// </summary>
public static class Parametros
{
    private const NumberStyles Estilo = NumberStyles.AllowLeadingSign | NumberStyles.AllowDecimalPoint;

    public static decimal? Decimal(string? texto)
    {
        if (string.IsNullOrWhiteSpace(texto))
        {
            return null;
        }
        return decimal.TryParse(texto.Trim(), Estilo, CultureInfo.InvariantCulture, out decimal valor)
            ? valor : throw new ExcepcionServicio(CodigoError.Data001);
    }

    public static long? Entero(string? texto)
    {
        if (string.IsNullOrWhiteSpace(texto))
        {
            return null;
        }
        return long.TryParse(texto.Trim(), NumberStyles.None, CultureInfo.InvariantCulture, out long valor)
            ? valor : throw new ExcepcionServicio(CodigoError.Data001);
    }
}
