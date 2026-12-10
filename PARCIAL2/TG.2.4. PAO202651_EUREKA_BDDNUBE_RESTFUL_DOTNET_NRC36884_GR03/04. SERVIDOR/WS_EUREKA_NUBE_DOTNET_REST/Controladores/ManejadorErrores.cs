using EurekaNube.Nucleo.Modelo;
using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Mvc.Filters;
using Microsoft.AspNetCore.WebUtilities;

namespace WS_EUREKA_NUBE_DOTNET_REST.Controladores;

/// <summary>Cuerpo JSON de todo error: {"estado":"ERROR","codigo":"CTA-001","mensaje":"..."}.</summary>
public sealed record ErrorRest(string Codigo, string Mensaje)
{
    [System.Text.Json.Serialization.JsonPropertyOrder(-1)] public string Estado { get; } = "ERROR";
}

/// <summary>
/// Convierte la ExcepcionServicio del núcleo en JSON con su código HTTP (sección 4.2 del README del
/// grupo). Un recurso ajeno responde 404 igual que uno inexistente, para no revelar qué existe.
/// </summary>
public class ManejadorErrores(ILogger<ManejadorErrores> log) : IExceptionFilter
{
    public void OnException(ExceptionContext contexto)
    {
        if (contexto.Exception is ExcepcionServicio negocio)
        {
            if (negocio.Error == CodigoError.Sys001)
            {
                log.LogError(negocio.InnerException, "Error del sistema en {Ruta}", contexto.HttpContext.Request.Path);
            }
            contexto.Result = Respuesta(negocio.Error);
        }
        else
        {
            log.LogError(contexto.Exception, "Error no controlado en {Ruta}", contexto.HttpContext.Request.Path);
            contexto.Result = Respuesta(CodigoError.Sys001);
        }
        contexto.ExceptionHandled = true;
    }

    public static IActionResult Respuesta(CodigoError error) =>
        new ObjectResult(new ErrorRest(error.Codigo, error.Mensaje)) { StatusCode = EstadoHttp(error.Codigo) };

    public static int EstadoHttp(string codigo) => codigo switch
    {
        "AUTH-005" => StatusCodes.Status403Forbidden,
        "CTA-001" or "AGE-001" or "QR-001" => StatusCodes.Status404NotFound,
        "QR-004" or "CLI-002" => StatusCodes.Status409Conflict,
        "EXT-001" or "EXT-002" => StatusCodes.Status503ServiceUnavailable,
        "SYS-001" => StatusCodes.Status500InternalServerError,
        _ when codigo.StartsWith("AUTH") => StatusCodes.Status401Unauthorized,
        _ => StatusCodes.Status400BadRequest
    };

    /// <summary>Ruta inexistente, método no permitido, etc.: también JSON, con código HTTP-404, HTTP-405...</summary>
    public static Task EscribirEstadoHttp(HttpContext http)
    {
        int estado = http.Response.StatusCode;
        return http.Response.WriteAsJsonAsync(new ErrorRest("HTTP-" + estado, ReasonPhrases.GetReasonPhrase(estado)));
    }
}
