using System.Text.RegularExpressions;
using EurekaNube.Nucleo.Modelo;

namespace EurekaNube.Nucleo.Servicios;

/// <summary>Validaciones de formato compartidas (RNF-009): fallan antes de tocar la base.</summary>
public static partial class Validacion
{
    public const decimal Maximo = 9_999_999_999.99m;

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

    /// <summary>Código de cuenta: 8 dígitos (DATA-001).</summary>
    public static string Cuenta(string? cuenta)
    {
        string codigo = cuenta?.Trim() ?? "";
        return FormatoCuenta().IsMatch(codigo) ? codigo : throw new ExcepcionServicio(CodigoError.Data001);
    }

    /// <summary>Código de cliente: 5 dígitos (DATA-001).</summary>
    public static string CodigoCliente(string? codigo)
    {
        string limpio = codigo?.Trim() ?? "";
        return FormatoCliente().IsMatch(limpio) ? limpio : throw new ExcepcionServicio(CodigoError.Data001);
    }

    /// <summary>Importe mayor que cero, con 2 decimales como máximo y no mayor al tope (MOV-001).</summary>
    public static decimal Importe(decimal? importe)
    {
        if (importe == null || importe.Value <= 0 || decimal.Round(importe.Value, 2) != importe.Value || importe.Value > Maximo)
        {
            throw new ExcepcionServicio(CodigoError.Mov001);
        }
        return importe.Value;
    }

    /// <summary>Un saldo resultante no puede pasar del tope de DECIMAL(12,2) (MOV-001).</summary>
    public static void SaldoMaximo(decimal valor)
    {
        if (valor > Maximo)
        {
            throw new ExcepcionServicio(CodigoError.Mov001);
        }
    }

    /// <summary>Texto obligatorio con largo máximo (DATA-001).</summary>
    public static string Texto(string? texto, int maximo)
    {
        string limpio = texto?.Trim() ?? "";
        return limpio.Length == 0 || limpio.Length > maximo ? throw new ExcepcionServicio(CodigoError.Data001) : limpio;
    }

    /// <summary>Texto opcional: null si viene vacío; DATA-001 si es demasiado largo.</summary>
    public static string? TextoOpcional(string? texto, int maximo)
    {
        string limpio = texto?.Trim() ?? "";
        if (limpio.Length == 0)
        {
            return null;
        }
        return limpio.Length > maximo ? throw new ExcepcionServicio(CodigoError.Data001) : limpio;
    }

    /// <summary>
    /// Cédula ecuatoriana: 10 dígitos, provincia 01-24 (o 30, ecuatorianos en el exterior), tercer
    /// dígito menor que 6 y dígito verificador por módulo 10.
    /// </summary>
    public static bool EsCedula(string? cedula)
    {
        if (cedula == null || cedula.Length != 10 || !cedula.All(char.IsAsciiDigit))
        {
            return false;
        }
        int provincia = int.Parse(cedula[..2]);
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
        int verificador = (10 - suma % 10) % 10;
        return verificador == cedula[9] - '0';
    }

    public static bool EsCorreo(string? correo) => correo != null && correo.Length <= 50 && FormatoCorreo().IsMatch(correo);

    /// <summary>Teléfono ecuatoriano: fijo (02…, 7 a 9 dígitos) o celular (09…, 10 dígitos).</summary>
    public static bool EsTelefono(string? telefono) => telefono != null && FormatoTelefono().IsMatch(telefono);

    public static bool EsUsuario(string? usuario) => usuario != null && FormatoUsuario().IsMatch(usuario);

    /// <summary>RUC de 13 dígitos que termina en 001.</summary>
    public static bool EsRuc(string? ruc) => ruc != null && FormatoRuc().IsMatch(ruc) && ruc.EndsWith("001");
}
