using Microsoft.Maui.Controls.Shapes;
using ZXing.Net.Maui;
using ZXing.Net.Maui.Controls;

namespace ec.edu.monster;

/// <summary>
/// Página del escáner con la paleta "Azul": barra con el título, la vista de la cámara con un marco guía y
/// los botones Linterna y Cancelar. Se cierra sola al leer el primer QR; Cancelar o el botón Atrás de
/// Android la cierran sin resultado.
/// </summary>
internal sealed class PaginaEscanerQR : ContentPage
{
    private static readonly Color AzulAccion = Color.FromArgb("#1D56CC");
    private static readonly Color AzulOscuro = Color.FromArgb("#0B1D44");
    private static readonly Color Superficie = Color.FromArgb("#F5F8FC");
    private static readonly Color Texto = Color.FromArgb("#141C31");
    private static readonly Color TextoSecundario = Color.FromArgb("#4A5A78");
    private static readonly Color Blanco = Color.FromArgb("#FFFFFF");

    private readonly TaskCompletionSource<string?> resultado = new(TaskCreationOptions.RunContinuationsAsynchronously);
    private readonly CameraBarcodeReaderView camara;
    private readonly Button linterna;

    public PaginaEscanerQR()
    {
        BackgroundColor = AzulOscuro;
        SafeAreaEdges = SafeAreaEdges.All;

        camara = new CameraBarcodeReaderView
        {
            Options = new BarcodeReaderOptions
            {
                Formats = BarcodeFormat.QrCode,
                AutoRotate = true,
                Multiple = false
            },
            IsDetecting = true
        };
        camara.BarcodesDetected += AlDetectar;

        // Marco guía en el centro de la cámara (solo orienta: se lee el QR en cualquier parte de la imagen)
        Border marco = new()
        {
            WidthRequest = 240,
            HeightRequest = 240,
            Stroke = Blanco,
            StrokeThickness = 3,
            StrokeShape = new RoundRectangle { CornerRadius = 20 },
            BackgroundColor = Colors.Transparent,
            HorizontalOptions = LayoutOptions.Center,
            VerticalOptions = LayoutOptions.Center,
            InputTransparent = true
        };

        linterna = Boton("Linterna", Superficie, AzulAccion);
        linterna.Clicked += (_, _) => CambiarLinterna();
        Button cancelar = Boton("Cancelar", AzulAccion, Blanco);
        cancelar.Clicked += async (_, _) => await Cerrar(null);

        Grid contenido = new()
        {
            RowDefinitions =
            {
                new RowDefinition(GridLength.Auto),
                new RowDefinition(GridLength.Star),
                new RowDefinition(GridLength.Auto)
            }
        };
        contenido.Add(new VerticalStackLayout
        {
            BackgroundColor = Superficie,
            Padding = new Thickness(20, 16),
            Spacing = 4,
            Children =
            {
                new Label { Text = "Escanear el QR del cobro", FontSize = 20, FontAttributes = FontAttributes.Bold, TextColor = Texto },
                new Label { Text = "Apunta la cámara al código QR que muestra el comercio.", FontSize = 14, TextColor = TextoSecundario }
            }
        }, 0, 0);
        contenido.Add(new Grid { Children = { camara, marco } }, 0, 1);
        contenido.Add(new Grid
        {
            BackgroundColor = Superficie,
            Padding = new Thickness(20, 16),
            ColumnSpacing = 12,
            ColumnDefinitions = { new ColumnDefinition(GridLength.Star), new ColumnDefinition(GridLength.Star) },
            Children = { linterna, cancelar }
        }, 0, 2);
        Grid.SetColumn(cancelar, 1);
        Content = contenido;
    }

    /// <summary>Contenido del QR, o null si el usuario canceló.</summary>
    public Task<string?> Resultado => resultado.Task;

    private static Button Boton(string texto, Color fondo, Color colorTexto) => new()
    {
        Text = texto,
        BackgroundColor = fondo,
        TextColor = colorTexto,
        BorderColor = AzulAccion,
        BorderWidth = 1,
        CornerRadius = 12,
        FontAttributes = FontAttributes.Bold,
        HeightRequest = 48
    };

    private void CambiarLinterna()
    {
        camara.IsTorchOn = !camara.IsTorchOn;
        linterna.Text = camara.IsTorchOn ? "Apagar linterna" : "Linterna";
    }

    private void AlDetectar(object? sender, BarcodeDetectionEventArgs e)
    {
        string? valor = e.Results?.FirstOrDefault(r => !string.IsNullOrWhiteSpace(r.Value))?.Value;
        if (valor == null || resultado.Task.IsCompleted)
        {
            return;
        }
        camara.IsDetecting = false;
        MainThread.BeginInvokeOnMainThread(async () => await Cerrar(valor));
    }

    private async Task Cerrar(string? valor)
    {
        if (!resultado.TrySetResult(valor))
        {
            return;
        }
        camara.IsDetecting = false;
        camara.IsTorchOn = false;
        await Navigation.PopModalAsync(true);
    }

    /// <summary>Atrás de Android: se cierra sin resultado.</summary>
    protected override bool OnBackButtonPressed()
    {
        _ = Cerrar(null);
        return true;
    }

    protected override void OnDisappearing()
    {
        base.OnDisappearing();
        camara.IsDetecting = false;
        resultado.TrySetResult(null);
    }
}
