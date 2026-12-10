using EurekaNube.Nucleo.Modelo;
using EurekaNube.Nucleo.Seguridad;
using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Mvc.Filters;
using WS_EUREKA_NUBE_DOTNET_REST.Controladores;

namespace WS_EUREKA_NUBE_DOTNET_REST.Seguridad;

/// <summary>
/// Filtro de autenticación (el de TG.1.4, con el núcleo v2). Lee "Authorization: Bearer &lt;token&gt;",
/// lo valida con GestorToken y deja la Sesion, con su rol, en la petición. Si falla corta con 401 y
/// el mismo JSON de error de los demás. El rol lo comprueba cada servicio del núcleo (AUTH-005).
/// </summary>
public class ManejadorAutenticacion : IAuthorizationFilter
{
    public const string PropiedadSesion = "sesion";
    private const string Prefijo = "Bearer ";

    public void OnAuthorization(AuthorizationFilterContext contexto)
    {
        try
        {
            contexto.HttpContext.Items[PropiedadSesion] =
                GestorToken.Instancia.Validar(LeerToken(contexto.HttpContext.Request.Headers.Authorization));
        }
        catch (ExcepcionServicio e)
        {
            contexto.Result = ManejadorErrores.Respuesta(e.Error);
        }
    }

    /// <summary>Token de la cabecera Authorization, o null. También lo usa cerrar-sesion.</summary>
    public static string? LeerToken(string? cabecera) =>
        cabecera != null && cabecera.StartsWith(Prefijo, StringComparison.OrdinalIgnoreCase) ? cabecera[Prefijo.Length..].Trim() : null;
}

/// <summary>Marca un controlador como protegido: exige el token en todas sus rutas.</summary>
[AttributeUsage(AttributeTargets.Class)]
public sealed class ProtegidoAttribute() : TypeFilterAttribute(typeof(ManejadorAutenticacion));
