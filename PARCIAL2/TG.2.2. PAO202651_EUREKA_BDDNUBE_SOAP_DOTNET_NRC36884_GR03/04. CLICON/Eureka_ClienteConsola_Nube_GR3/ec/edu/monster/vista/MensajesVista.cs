using System.Globalization;
using System.Text;
using ec.edu.monster.modelo;

namespace ec.edu.monster.vista;

/// <summary>Salida por consola con los colores de TG.1.2 (paleta "Azul" en modo texto).</summary>
public class MensajesVista
{
    private const int AnchoRecuadro = 62;

    public void MostrarBanner(string banner) => Escribir(banner, ConsoleColor.Cyan);

    public void MostrarTitulo(string titulo)
    {
        string texto = SinTildes(titulo);
        Console.WriteLine();
        Escribir(texto, ConsoleColor.Yellow);
        Console.WriteLine(new string('-', texto.Length));
    }

    public void MostrarMensaje(string mensaje) => Console.WriteLine(SinTildes(mensaje));

    public void MostrarExito(string mensaje) => Escribir(SinTildes(mensaje), ConsoleColor.Green);

    public void MostrarAdvertencia(string mensaje) => Escribir("AVISO: " + SinTildes(mensaje), ConsoleColor.DarkYellow);

    public void MostrarError(string mensaje) => Escribir("ERROR: " + SinTildes(mensaje), ConsoleColor.Red);

    public void MostrarErrorServicio(ErrorServicioModelo error) =>
        MostrarError((error.Codigo == null ? "" : "[" + error.Codigo + "] ") + error.Message);

    public void MostrarRecuadro(IEnumerable<string> lineas)
    {
        int anchoTexto = AnchoRecuadro - 4;
        string borde = "+" + new string('-', AnchoRecuadro - 2) + "+";
        var texto = new StringBuilder(borde).AppendLine();
        foreach (string linea in lineas)
        {
            string contenido = SinTildes(linea);
            if (contenido.Length > anchoTexto)
            {
                contenido = contenido[..anchoTexto];
            }
            texto.Append("| ").Append(contenido.PadRight(anchoTexto)).Append(" |").AppendLine();
        }
        texto.Append(borde);
        Escribir(texto.ToString(), ConsoleColor.Cyan);
    }

    /// <summary>Tabla con encabezado y separadores; formato al estilo de string.Format.</summary>
    public void MostrarTabla(string formato, object[] encabezado, IEnumerable<object?[]> filas)
    {
        string titulo = string.Format(CultureInfo.InvariantCulture, formato, encabezado);
        string separador = new('-', titulo.Length);
        MostrarMensaje(titulo);
        MostrarMensaje(separador);
        foreach (object?[] fila in filas)
        {
            MostrarMensaje(string.Format(CultureInfo.InvariantCulture, formato, fila));
        }
        MostrarMensaje(separador);
    }

    public void MostrarErrorFatal(Exception error) => Escribir("Error fatal: " + SinTildes(error.Message), ConsoleColor.Red);

    public void EsperarSalida()
    {
        Console.WriteLine("Presione cualquier tecla para salir...");
        if (!Console.IsInputRedirected)
        {
            Console.ReadKey(true);
        }
    }

    public static string FormatoImporte(decimal? importe) =>
        importe.HasValue ? importe.Value.ToString("N2", CultureInfo.InvariantCulture) : "-";

    /// <summary>Recorta un texto para una columna de la tabla.</summary>
    public static string Corto(string? texto, int maximo) =>
        texto == null ? "" : texto.Length <= maximo ? texto : texto[..(maximo - 1)] + ".";

    private static void Escribir(string texto, ConsoleColor color)
    {
        Console.ForegroundColor = color;
        Console.WriteLine(texto);
        Console.ResetColor();
    }

    // La consola no muestra bien tildes ni la letra ñ: "Sesión" -> "Sesion", "Rumiñahui" -> "Ruminahui"
    public static string SinTildes(string? texto)
    {
        if (texto == null)
        {
            return "";
        }
        var resultado = new StringBuilder();
        foreach (char caracter in texto.Normalize(NormalizationForm.FormKD))
        {
            if (caracter <= 0x7F)
            {
                resultado.Append(caracter);
            }
        }
        return resultado.ToString();
    }
}
