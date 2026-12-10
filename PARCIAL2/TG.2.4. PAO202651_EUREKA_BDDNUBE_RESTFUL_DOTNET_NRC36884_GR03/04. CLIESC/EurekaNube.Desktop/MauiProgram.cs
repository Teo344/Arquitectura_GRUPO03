using System.Text.Json;
using ec.edu.monster.servicio;
using ec.edu.monster.vista;
using Microsoft.Extensions.Logging;

namespace ec.edu.monster;

/// <summary>
/// Registra los servicios de EurekaNube.Shared y la vista Blazor de la aplicación de escritorio. Aquí se
/// elige la implementación de IServicioEureka: en TG.2.4 es ServicioEurekaRest (HttpClient); en
/// TG.2.2 se registra la de SOAP y las pantallas son las mismas.
/// </summary>
public static class MauiProgram
{
    private const string ArchivoConfiguracion = "appsettings.json";
    private const string VariableUrl = "Eureka_Servidor__Url";

    public static MauiApp CreateMauiApp()
    {
        MauiAppBuilder builder = MauiApp.CreateBuilder();
        builder.UseMauiApp<App>();

        builder.Services.AddSingleton(LeerOpciones());
        builder.Services.AddSingleton<IServicioEureka, ServicioEurekaRest>();
        builder.Services.AddSingleton<ILectorQR, LectorQRImagen>();
        builder.Services.AddSingleton<EstadoSesion>();

        builder.Services.AddMauiBlazorWebView();
#if DEBUG
        builder.Services.AddBlazorWebViewDeveloperTools();
        builder.Logging.AddDebug();
#endif
        return builder.Build();
    }

    /// <summary>
    /// La URL del servidor sale de Servidor:Url en appsettings.json (Resources/Raw, copiado junto al
    /// ejecutable: se puede editar ahí sin recompilar). La variable de entorno Eureka_Servidor__Url, la misma
    /// de la consola, tiene prioridad. Sin ninguna de las dos se usa http://localhost:8197.
    /// </summary>
    private static OpcionesCliente LeerOpciones()
    {
        OpcionesCliente opciones = new()
        {
            NombreEquipo = Environment.MachineName,
            NombreCliente = "Cliente de escritorio"
        };
        try
        {
            using Stream entrada = FileSystem.OpenAppPackageFileAsync(ArchivoConfiguracion).GetAwaiter().GetResult();
            using JsonDocument documento = JsonDocument.Parse(entrada);
            if (documento.RootElement.TryGetProperty("Servidor", out JsonElement servidor)
                && servidor.TryGetProperty("Url", out JsonElement url)
                && !string.IsNullOrWhiteSpace(url.GetString()))
            {
                opciones.UrlServidor = url.GetString()!.Trim();
            }
        }
        catch (Exception ex) when (ex is FileNotFoundException || ex is JsonException || ex is InvalidOperationException)
        {
            // Se mantiene la URL por defecto
        }
        string? entorno = Environment.GetEnvironmentVariable(VariableUrl);
        if (!string.IsNullOrWhiteSpace(entorno))
        {
            opciones.UrlServidor = entorno.Trim();
        }
        return opciones;
    }
}
