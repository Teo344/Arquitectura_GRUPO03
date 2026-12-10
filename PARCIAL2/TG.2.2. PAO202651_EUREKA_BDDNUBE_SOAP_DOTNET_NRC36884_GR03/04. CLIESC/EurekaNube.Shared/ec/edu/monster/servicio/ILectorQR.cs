namespace ec.edu.monster.servicio;

/// <summary>
/// Lectura del QR de un cobro, propia de cada aplicación: el escritorio decodifica una imagen elegida con
/// ZXing.Net y el móvil usa la cámara (ZXing.Net.Maui). Si la aplicación no la registra, la pantalla de
/// pago solo ofrece pegar el contenido. No es una API externa: la imagen se decodifica en el equipo.
/// </summary>
public interface ILectorQR
{
    /// <summary>Texto del botón: "Elegir imagen del QR", "Escanear con la cámara"…</summary>
    string TextoAccion { get; }

    /// <summary>
    /// Devuelve el contenido del QR (la URL .../PagosQR/Resolver/&lt;token&gt;), o null si el usuario canceló.
    /// Lanza ArgumentException con un mensaje para el usuario si la imagen no tiene un QR legible.
    /// </summary>
    Task<string?> LeerAsync();
}
