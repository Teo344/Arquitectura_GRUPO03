using System.Globalization;
using System.Text.RegularExpressions;

namespace ec.edu.monster.controlador;

/// <summary>
/// Validaciones de formato en el cliente, con las mismas reglas de EurekaNube.Nucleo/Servicios/Validacion.cs.
/// Solo orientan al usuario antes de enviar: el servidor vuelve a validar todo (DATA-001, MOV-001, CLI-001…).
/// Lanzan ArgumentException con el mensaje que se muestra.
/// </summary>
public static partial class Validaciones
{
    /// <summary>Mayor valor que admite DECIMAL(12,2) en la base.</summary>
    public const decimal ImporteMaximo = 9_999_999_999.99m;

    [GeneratedRegex("^[0-9]{8}$")]
    private static partial Regex FormatoCuenta();

    [GeneratedRegex("^[0-9]{5}$")]
    private static partial Regex FormatoCliente();

    [GeneratedRegex(@"^[^@\s]+@[^@\s]+\.[A-Za-z]{2,}$")]
    private static partial Regex FormatoCorreo();

    [GeneratedRegex(@"^0[0-9]{6,9}$")]
    private static partial Regex FormatoTelefono();

    [GeneratedRegex("^[A-Za-z0-9._]{4,30}$")]
    private static partial Regex FormatoUsuario();

    [GeneratedRegex("^[0-9]{13}$")]
    private static partial Regex FormatoRuc();

    [GeneratedRegex("^[A-Z]{3}$")]
    private static partial Regex FormatoMoneda();

    /// <summary>Código de cuenta de 8 dígitos. Devuelve el código sin espacios.</summary>
    public static string Cuenta(string? cuenta, string nombre = "La cuenta")
    {
        string codigo = cuenta?.Trim() ?? "";
        return FormatoCuenta().IsMatch(codigo)
            ? codigo
            : throw new ArgumentException(nombre + " debe tener exactamente 8 dígitos (por ejemplo 00100001).");
    }

    /// <summary>Código de cliente de 5 dígitos.</summary>
    public static string CodigoCliente(string? codigo)
    {
        string limpio = codigo?.Trim() ?? "";
        return FormatoCliente().IsMatch(limpio)
            ? limpio
            : throw new ArgumentException("El código de cliente debe tener 5 dígitos (por ejemplo 00001).");
    }

    /// <summary>Acepta coma o punto decimal; el dinero se maneja siempre con decimal (MOV-001).</summary>
    public static decimal Importe(string? texto, string nombre = "el importe")
    {
        string valor = texto?.Trim().Replace(',', '.') ?? "";
        if (valor.Length == 0)
        {
            throw new ArgumentException("Ingresa " + nombre + ".");
        }
        if (!decimal.TryParse(valor, NumberStyles.AllowLeadingSign | NumberStyles.AllowDecimalPoint,
                CultureInfo.InvariantCulture, out decimal importe))
        {
            throw new ArgumentException("Ingresa un importe numérico válido, por ejemplo 150.50");
        }
        return Importe(importe);
    }

    public static decimal Importe(decimal? importe)
    {
        if (importe == null || importe <= 0 || decimal.Round(importe.Value, 2) != importe.Value)
        {
            throw new ArgumentException("El importe debe ser mayor que cero y tener como máximo dos decimales.");
        }
        if (importe > ImporteMaximo)
        {
            throw new ArgumentException("El importe no puede superar 9999999999.99.");
        }
        return importe.Value;
    }

    /// <summary>Código ISO de 3 letras (CNV-001).</summary>
    public static string Moneda(string? moneda, string nombre = "La moneda")
    {
        string codigo = moneda?.Trim().ToUpperInvariant() ?? "";
        return FormatoMoneda().IsMatch(codigo)
            ? codigo
            : throw new ArgumentException(nombre + " debe ser un código ISO de 3 letras (USD, EUR, PEN).");
    }

    /// <summary>Latitud y longitud en grados decimales (punto o coma).</summary>
    public static (decimal Latitud, decimal Longitud) Coordenadas(string? latitud, string? longitud)
    {
        decimal lat = Numero(latitud, "la latitud");
        decimal lon = Numero(longitud, "la longitud");
        if (lat < -90 || lat > 90 || lon < -180 || lon > 180)
        {
            throw new ArgumentException("La latitud va de -90 a 90 y la longitud de -180 a 180 (Quito: -0.18, -78.48).");
        }
        return (lat, lon);
    }

    private static decimal Numero(string? texto, string nombre)
    {
        string valor = texto?.Trim().Replace(',', '.') ?? "";
        if (valor.Length == 0)
        {
            throw new ArgumentException("Ingresa " + nombre + " o elige un punto de Quito.");
        }
        return decimal.TryParse(valor, NumberStyles.Float, CultureInfo.InvariantCulture, out decimal numero)
            ? numero
            : throw new ArgumentException("Ingresa " + nombre + " como número decimal, por ejemplo -0.1807");
    }

    /// <summary>Texto obligatorio con largo máximo.</summary>
    public static string Texto(string? texto, int maximo, string nombre)
    {
        string limpio = texto?.Trim() ?? "";
        if (limpio.Length == 0)
        {
            throw new ArgumentException("Ingresa " + nombre + ".");
        }
        return limpio.Length > maximo ? throw new ArgumentException($"{Primera(nombre)} admite máximo {maximo} caracteres.") : limpio;
    }

    /// <summary>Texto opcional: null si viene vacío.</summary>
    public static string? TextoOpcional(string? texto, int maximo, string nombre)
    {
        string limpio = texto?.Trim() ?? "";
        if (limpio.Length == 0)
        {
            return null;
        }
        return limpio.Length > maximo ? throw new ArgumentException($"{Primera(nombre)} admite máximo {maximo} caracteres.") : limpio;
    }

    /// <summary>
    /// Cédula ecuatoriana: 10 dígitos, provincia 01-24 (o 30), tercer dígito menor que 6 y verificador
    /// por módulo 10. Es la misma regla del servidor (CLI-001).
    /// </summary>
    public static bool EsCedula(string? cedula)
    {
        if (cedula == null || cedula.Length != 10 || !cedula.All(char.IsAsciiDigit))
        {
            return false;
        }
        int provincia = int.Parse(cedula[..2], CultureInfo.InvariantCulture);
        if (!((provincia >= 1 && provincia <= 24) || provincia == 30) || cedula[2] - '0' >= 6)
        {
            return false;
        }
        int suma = 0;
        for (int i = 0; i < 9; i++)
        {
            int valor = (cedula[i] - '0') * (i % 2 == 0 ? 2 : 1);
            suma += valor > 9 ? valor - 9 : valor;
        }
        return (10 - suma % 10) % 10 == cedula[9] - '0';
    }

    public static bool EsCorreo(string? correo) => correo != null && correo.Length <= 50 && FormatoCorreo().IsMatch(correo);

    /// <summary>Fijo (02…, 7 a 9 dígitos) o celular (09…, 10 dígitos).</summary>
    public static bool EsTelefono(string? telefono) => telefono != null && FormatoTelefono().IsMatch(telefono);

    public static bool EsUsuario(string? usuario) => usuario != null && FormatoUsuario().IsMatch(usuario);

    /// <summary>RUC de 13 dígitos que termina en 001.</summary>
    public static bool EsRuc(string? ruc) => ruc != null && FormatoRuc().IsMatch(ruc) && ruc.EndsWith("001", StringComparison.Ordinal);

    private static string Primera(string texto) => texto.Length == 0 ? texto : char.ToUpperInvariant(texto[0]) + texto[1..];
}
