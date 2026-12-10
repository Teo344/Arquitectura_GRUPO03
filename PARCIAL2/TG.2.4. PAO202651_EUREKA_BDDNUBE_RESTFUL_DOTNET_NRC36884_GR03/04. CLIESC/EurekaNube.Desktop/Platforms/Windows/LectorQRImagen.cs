using ec.edu.monster.servicio;
using Windows.Graphics.Imaging;
using Windows.Storage.Streams;
using ZXing;
using ZXing.Common;

namespace ec.edu.monster;

/// <summary>
/// Lector de QR del escritorio: el usuario elige una imagen (captura o foto del QR del cobro), Windows la
/// decodifica a píxeles BGRA y ZXing.Net busca el código QR. Todo ocurre en la PC: no es una API externa.
/// </summary>
public sealed class LectorQRImagen : ILectorQR
{
    public string TextoAccion => "Elegir imagen del QR";

    public async Task<string?> LeerAsync()
    {
        FileResult? archivo = await MainThread.InvokeOnMainThreadAsync(() => FilePicker.Default.PickAsync(new PickOptions
        {
            PickerTitle = "Elige la imagen del código QR del cobro",
            FileTypes = FilePickerFileType.Images
        }));
        if (archivo == null)
        {
            return null;
        }

        byte[] pixeles;
        int ancho, alto;
        try
        {
            // BitmapDecoder necesita un flujo con posición: se copia la imagen a memoria
            using MemoryStream memoria = new();
            await using (Stream entrada = await archivo.OpenReadAsync())
            {
                await entrada.CopyToAsync(memoria);
            }
            memoria.Position = 0;
            using IRandomAccessStream flujo = memoria.AsRandomAccessStream();
            BitmapDecoder decodificador = await BitmapDecoder.CreateAsync(flujo);
            PixelDataProvider datos = await decodificador.GetPixelDataAsync(BitmapPixelFormat.Bgra8, BitmapAlphaMode.Ignore,
                new BitmapTransform(), ExifOrientationMode.RespectExifOrientation, ColorManagementMode.DoNotColorManage);
            pixeles = datos.DetachPixelData();
            ancho = (int)decodificador.OrientedPixelWidth;
            alto = (int)decodificador.OrientedPixelHeight;
        }
        catch (Exception ex) when (ex is not OperationCanceledException)
        {
            throw new ArgumentException("No se pudo abrir la imagen elegida. Usa un archivo PNG o JPG.");
        }

        BarcodeReaderGeneric lector = new()
        {
            AutoRotate = true,
            Options = new DecodingOptions { TryHarder = true, PossibleFormats = [BarcodeFormat.QR_CODE] }
        };
        Result? resultado = lector.Decode(new RGBLuminanceSource(pixeles, ancho, alto, RGBLuminanceSource.BitmapFormat.BGRA32));
        if (resultado == null || string.IsNullOrWhiteSpace(resultado.Text))
        {
            throw new ArgumentException("No se encontró un código QR legible en la imagen. Prueba con una captura más nítida.");
        }
        return resultado.Text.Trim();
    }
}
