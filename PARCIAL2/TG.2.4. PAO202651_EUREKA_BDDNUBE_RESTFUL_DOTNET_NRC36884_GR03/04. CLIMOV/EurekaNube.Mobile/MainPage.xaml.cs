namespace ec.edu.monster;

public partial class MainPage : ContentPage
{
    public MainPage()
    {
        InitializeComponent();
#if ANDROID
        blazorWebView.BlazorWebViewInitialized += AlInicializarWebViewAndroid;
#endif
    }

#if ANDROID
    private void AlInicializarWebViewAndroid(object? sender, Microsoft.AspNetCore.Components.WebView.BlazorWebViewInitializedEventArgs e)
    {
        Android.Webkit.WebView webView = e.WebView;
        webView.Settings.MediaPlaybackRequiresUserGesture = false;
        webView.Settings.SetGeolocationEnabled(true);
        Android.Webkit.WebChromeClient? anterior = OperatingSystem.IsAndroidVersionAtLeast(26) ? webView.WebChromeClient : null;
        webView.SetWebChromeClient(new PermisosWebChromeClient(anterior));
    }

    /// <summary>
    /// Concede al BlazorWebView de Android acceso a la cámara (escáner QR) y ubicación (mapa de agencias)
    /// solicitando los permisos nativos de Android y preservando el selector de archivos del WebChromeClient original.
    /// </summary>
    private sealed class PermisosWebChromeClient : Android.Webkit.WebChromeClient
    {
        private readonly Android.Webkit.WebChromeClient? anterior;

        public PermisosWebChromeClient(Android.Webkit.WebChromeClient? anterior)
        {
            this.anterior = anterior;
        }

        public override async void OnPermissionRequest(Android.Webkit.PermissionRequest? request)
        {
            if (request == null) return;
            try
            {
                string[]? recursos = request.GetResources();
                if (recursos != null && recursos.Contains(Android.Webkit.PermissionRequest.ResourceVideoCapture))
                {
                    PermissionStatus estado = await MainThread.InvokeOnMainThreadAsync(() => Permissions.RequestAsync<Permissions.Camera>());
                    if (estado == PermissionStatus.Granted)
                    {
                        request.Grant(recursos);
                        return;
                    }
                }
                request.Deny();
            }
            catch
            {
                try { request.Deny(); } catch { }
            }
        }

        public override async void OnGeolocationPermissionsShowPrompt(string? origin, Android.Webkit.GeolocationPermissions.ICallback? callback)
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

        public override bool OnShowFileChooser(Android.Webkit.WebView? webView, Android.Webkit.IValueCallback? filePathCallback, FileChooserParams? fileChooserParams)
        {
            return anterior?.OnShowFileChooser(webView, filePathCallback, fileChooserParams)
                ?? base.OnShowFileChooser(webView, filePathCallback, fileChooserParams);
        }
    }
#endif
}
