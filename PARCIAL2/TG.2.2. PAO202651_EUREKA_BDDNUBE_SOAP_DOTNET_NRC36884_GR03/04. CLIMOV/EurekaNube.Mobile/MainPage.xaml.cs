using Microsoft.AspNetCore.Components.WebView;

namespace ec.edu.monster;

public partial class MainPage : ContentPage
{
    public MainPage()
    {
        InitializeComponent();
    }

    /// <summary>
    /// El lector de QR (html5-qrcode, el mismo del cliente web) usa la cámara desde la vista. En
    /// Android la vista web pide ese permiso a la aplicación: aquí se concede si el usuario lo acepta.
    /// </summary>
    private void AlIniciarVista(object? sender, BlazorWebViewInitializedEventArgs e)
    {
#if ANDROID
        if (OperatingSystem.IsAndroidVersionAtLeast(26) && e.WebView.WebChromeClient is Android.Webkit.WebChromeClient original)
        {
            e.WebView.SetWebChromeClient(new ClienteChromeCamara(original));
        }
#endif
    }
}
