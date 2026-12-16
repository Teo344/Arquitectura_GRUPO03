using Microsoft.AspNetCore.Components.WebView;

namespace ec.edu.monster;

public partial class MainPage : ContentPage
{
    public MainPage()
    {
        InitializeComponent();
    }

    /// <summary>
    /// Configura el BlazorWebView de Android para el lector de QR (cámara en vivo y foto) y la
    /// geolocalización del mapa, igual que en TicketPremium FIFA.
    /// </summary>
    private void AlIniciarVista(object? sender, BlazorWebViewInitializedEventArgs e)
    {
#if ANDROID
        Android.Webkit.WebView webView = e.WebView;
        webView.Settings.MediaPlaybackRequiresUserGesture = false;
        webView.Settings.SetGeolocationEnabled(true);
        Android.Webkit.WebChromeClient? anterior = OperatingSystem.IsAndroidVersionAtLeast(26) ? webView.WebChromeClient : null;
        webView.SetWebChromeClient(new ClienteChromeCamara(anterior));
#endif
    }
}
