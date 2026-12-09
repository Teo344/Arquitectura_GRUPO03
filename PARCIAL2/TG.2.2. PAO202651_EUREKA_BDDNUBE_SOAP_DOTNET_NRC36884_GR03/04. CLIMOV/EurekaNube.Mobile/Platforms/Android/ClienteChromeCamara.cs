using Android.Runtime;
using Android.Webkit;

namespace ec.edu.monster;

/// <summary>
/// Envuelve el WebChromeClient de BlazorWebView: conserva su comportamiento (elegir una imagen
/// del QR, abrir enlaces externos) y además concede la cámara a la vista web cuando el usuario
/// acepta el permiso de Android.
/// </summary>
internal sealed class ClienteChromeCamara : WebChromeClient
{
    private readonly WebChromeClient original;

    public ClienteChromeCamara(WebChromeClient original)
    {
        this.original = original;
    }

    public override void OnPermissionRequest(PermissionRequest? solicitud)
    {
        if (solicitud == null)
        {
            return;
        }
        string[] recursos = solicitud.GetResources() ?? [];
        if (!recursos.Contains(PermissionRequest.ResourceVideoCapture))
        {
            solicitud.Deny();
            return;
        }
        MainThread.BeginInvokeOnMainThread(async () =>
        {
            PermissionStatus estado = await Permissions.RequestAsync<Permissions.Camera>();
            if (estado == PermissionStatus.Granted)
            {
                solicitud.Grant([PermissionRequest.ResourceVideoCapture]);
            }
            else
            {
                solicitud.Deny();
            }
        });
    }

    public override bool OnShowFileChooser(Android.Webkit.WebView? vista, IValueCallback? respuesta, FileChooserParams? parametros)
    {
        return original.OnShowFileChooser(vista, respuesta, parametros);
    }

    public override bool OnCreateWindow(Android.Webkit.WebView? vista, bool esDialogo, bool porUsuario, global::Android.OS.Message? mensaje)
    {
        return original.OnCreateWindow(vista, esDialogo, porUsuario, mensaje);
    }
}
