using System.Text.Json;
using ec.edu.monster.servicio;
using ec.edu.monster.vista;
using Microsoft.Extensions.Logging;

namespace ec.edu.monster;

/// <summary>Registra los servicios SOAP y la vista Blazor de la aplicación móvil.</summary>
public static class MauiProgram
{
    private const string ArchivoConfiguracion = "servidor.json";

    public static MauiApp CreateMauiApp()
    {
        MauiAppBuilder builder = MauiApp.CreateBuilder();
        builder.UseMauiApp<App>();

        builder.Services.AddSingleton(LeerOpciones());
        // 30 s: la ruta (OSRM) y la conversión (Frankfurter) dependen de APIs externas del servidor
        builder.Services.AddSingleton(new HttpClient { Timeout = TimeSpan.FromSeconds(30) });
        builder.Services.AddSingleton<ClienteSoap>();
        builder.Services.AddSingleton<AutenticacionSoapService>();
        builder.Services.AddSingleton<CuentaSoapService>();
        builder.Services.AddSingleton<TransaccionSoapService>();
        builder.Services.AddSingleton<ConversionSoapService>();
        builder.Services.AddSingleton<AgenciaSoapService>();
        builder.Services.AddSingleton<ClienteSoapService>();
        builder.Services.AddSingleton<PagoQRSoapService>();
        builder.Services.AddSingleton<EstadoSesion>();

        builder.Services.AddMauiBlazorWebView();
#if DEBUG
        builder.Services.AddBlazorWebViewDeveloperTools();
        builder.Logging.AddDebug();
#endif
        return builder.Build();
    }

    /// <summary>
    /// La URL del servidor se lee de Resources/Raw/servidor.json; si falta el archivo se usa
    /// http://localhost:8196/. El servidor escucha solo en localhost, por eso en el emulador se
    /// redirige el puerto con: adb reverse tcp:8196 tcp:8196
    /// </summary>
    private static OpcionesCliente LeerOpciones()
    {
        OpcionesCliente opciones = new()
        {
            // Nombre del dispositivo que el servidor guarda en la sesión
            NombreEquipo = DeviceInfo.Current.Manufacturer + " " + DeviceInfo.Current.Model,
            NombreCliente = "Cliente móvil"
        };
        try
        {
            using Stream entrada = FileSystem.OpenAppPackageFileAsync(ArchivoConfiguracion).GetAwaiter().GetResult();
            using JsonDocument documento = JsonDocument.Parse(entrada);
            if (documento.RootElement.TryGetProperty("urlServidor", out JsonElement url)
                && !string.IsNullOrWhiteSpace(url.GetString()))
            {
                opciones.UrlServidor = url.GetString()!;
            }
        }
        catch (Exception ex) when (ex is FileNotFoundException || ex is JsonException)
        {
            // Se mantiene la URL por defecto
        }
        return opciones;
    }
}
