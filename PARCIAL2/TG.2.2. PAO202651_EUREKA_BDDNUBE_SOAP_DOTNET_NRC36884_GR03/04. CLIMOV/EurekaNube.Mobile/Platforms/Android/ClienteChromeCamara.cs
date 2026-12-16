using Android.Webkit;

namespace ec.edu.monster;

/// <summary>
/// Concede al BlazorWebView de Android acceso a la cámara (escáner QR) y ubicación (mapa de agencias)
/// solicitando los permisos nativos de Android y preservando el selector de archivos del WebChromeClient original.
/// </summary>
internal sealed class ClienteChromeCamara : WebChromeClient
{
    private readonly WebChromeClient? anterior;

    public ClienteChromeCamara(WebChromeClient? anterior)
    {
        this.anterior = anterior;
    }

    public override async void OnPermissionRequest(PermissionRequest? solicitud)
    {
        if (solicitud == null) return;
        try
        {
            string[]? recursos = solicitud.GetResources();
            if (recursos != null && recursos.Contains(PermissionRequest.ResourceVideoCapture))
            {
                PermissionStatus estado = await MainThread.InvokeOnMainThreadAsync(() => Permissions.RequestAsync<Permissions.Camera>());
                if (estado == PermissionStatus.Granted)
                {
                    solicitud.Grant(recursos);
                    return;
                }
            }
            solicitud.Deny();
        }
        catch
        {
            try { solicitud.Deny(); } catch { }
        }
    }

    public override async void OnGeolocationPermissionsShowPrompt(string? origin, GeolocationPermissions.ICallback? callback)
    {
        if (callback == null) return;
        try
        {
            PermissionStatus estado = await MainThread.InvokeOnMainThreadAsync(() => Permissions.RequestAsync<Permissions.LocationWhenInUse>());
            callback.Invoke(origin, estado == PermissionStatus.Granted, false);
        }
        catch
        {
            callback.Invoke(origin, false, false);
        }
    }

    public override bool OnShowFileChooser(Android.Webkit.WebView? vista, IValueCallback? respuesta, FileChooserParams? parametros)
    {
        return anterior?.OnShowFileChooser(vista, respuesta, parametros)
            ?? base.OnShowFileChooser(vista, respuesta, parametros);
    }

    public override bool OnCreateWindow(Android.Webkit.WebView? vista, bool esDialogo, bool porUsuario, global::Android.OS.Message? mensaje)
    {
        return anterior?.OnCreateWindow(vista, esDialogo, porUsuario, mensaje)
            ?? base.OnCreateWindow(vista, esDialogo, porUsuario, mensaje);
    }
}
