using System.Text.Json;
using ec.edu.monster.servicio;
using ec.edu.monster.vista;
using Microsoft.Extensions.Logging;
using ZXing.Net.Maui.Controls;

namespace ec.edu.monster;

/// <summary>
/// Registra los servicios de EurekaNube.Shared y la vista Blazor de la aplicación móvil, igual que el
/// escritorio: IServicioEureka es ServicioEurekaRest (HttpClient) y el lector de QR es la cámara.
/// </summary>
public static class MauiProgram
{
    private const string ArchivoConfiguracion = "appsettings.json";

    public static MauiApp CreateMauiApp()
    {
        MauiAppBuilder builder = MauiApp.CreateBuilder();
        builder.UseMauiApp<App>();
        // Vista de cámara de ZXing.Net.Maui para la página del escáner
        builder.UseBarcodeReader();

        builder.Services.AddSingleton(LeerOpciones());
        builder.Services.AddSingleton<IServicioEureka, ServicioEurekaRest>();
        builder.Services.AddSingleton<ILectorQR, LectorQRCamara>();
        builder.Services.AddSingleton<EstadoSesion>();

        builder.Services.AddMauiBlazorWebView();
#if DEBUG
        builder.Services.AddBlazorWebViewDeveloperTools();
        builder.Logging.AddDebug();
#endif
        return builder.Build();
    }

    /// <summary>
    /// La URL del servidor sale de Servidor:Url en Resources/Raw/appsettings.json. Sin el archivo se usa
    /// http://10.0.2.2:8197: desde el emulador, 10.0.2.2 es el localhost del PC y Kestrel no valida el Host,
    /// así que no hace falta adb reverse. En un celular físico se pone la IP del PC o la URL de la EC2.
    /// </summary>
    private static OpcionesCliente LeerOpciones()
    {
        OpcionesCliente opciones = new()
        {
            UrlServidor = "http://10.0.2.2:8197",
            // Nombre del dispositivo que el servidor guarda en la sesión
            NombreEquipo = DeviceInfo.Current.Manufacturer + " " + DeviceInfo.Current.Model,
            NombreCliente = "Cliente móvil"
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
        return opciones;
    }
}
