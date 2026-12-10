using ec.edu.monster.servicio;

namespace ec.edu.monster;

/// <summary>
/// Lector de QR del móvil: pide el permiso de la cámara, abre la página del escáner (ZXing.Net.Maui) encima
/// de la vista Blazor y devuelve el contenido del primer QR que detecta. Todo ocurre en el celular: no es una
/// API externa. La pantalla de pago de EurekaNube.Shared sigue ofreciendo pegar el contenido a mano.
/// </summary>
public sealed class LectorQRCamara : ILectorQR
{
    public string TextoAccion => "Escanear con la cámara";

    public async Task<string?> LeerAsync()
    {
        PermissionStatus permiso = await MainThread.InvokeOnMainThreadAsync(Permissions.RequestAsync<Permissions.Camera>);
        if (permiso != PermissionStatus.Granted)
        {
            throw new ArgumentException("Para escanear el QR permite el uso de la cámara en los ajustes de Android, "
                + "o pega el contenido del QR.");
        }

        Page? actual = Application.Current?.Windows.FirstOrDefault()?.Page;
        if (actual == null)
        {
            throw new ArgumentException("No se pudo abrir la cámara. Pega el contenido del QR.");
        }

        PaginaEscanerQR escaner = new();
        await MainThread.InvokeOnMainThreadAsync(() => actual.Navigation.PushModalAsync(escaner, true));
        string? contenido = await escaner.Resultado;
        return string.IsNullOrWhiteSpace(contenido) ? null : contenido.Trim();
    }
}
