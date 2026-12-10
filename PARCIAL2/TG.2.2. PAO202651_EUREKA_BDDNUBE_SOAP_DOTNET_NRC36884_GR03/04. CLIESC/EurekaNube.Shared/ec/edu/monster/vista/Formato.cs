using System.Globalization;

namespace ec.edu.monster.vista;

/// <summary>Formato de datos para mostrar, igual en escritorio y móvil.</summary>
public static class Formato
{
    /// <summary>Importe con separador de miles y dos decimales: 6,900.00</summary>
    public static string Importe(decimal? importe) =>
        importe == null ? "-" : decimal.Round(importe.Value, 2).ToString("#,##0.00", CultureInfo.InvariantCulture);

    /// <summary>Importe con su moneda: 15.75 USD</summary>
    public static string Dinero(decimal? importe, string? moneda) => $"{Importe(importe)} {moneda}".Trim();

    /// <summary>Hora local (HH:mm) de la expiración de la sesión.</summary>
    public static string HoraLocal(DateTimeOffset fecha) => fecha.ToLocalTime().ToString("HH:mm", CultureInfo.InvariantCulture);

    /// <summary>Fecha del contrato (2026-12-09T10:15:00) como "09/12/2026 10:15".</summary>
    public static string FechaHora(string? iso)
    {
        if (DateTime.TryParse(iso, CultureInfo.InvariantCulture, DateTimeStyles.None, out DateTime fecha))
        {
            return fecha.ToString(iso!.Contains('T') ? "dd/MM/yyyy HH:mm" : "dd/MM/yyyy", CultureInfo.InvariantCulture);
        }
        return ValorO(iso);
    }

    /// <summary>Distancia: 850 m o 4.3 km.</summary>
    public static string Distancia(double metros) => metros < 1000
        ? Math.Round(metros).ToString("0", CultureInfo.InvariantCulture) + " m"
        : (metros / 1000).ToString("0.0", CultureInfo.InvariantCulture) + " km";

    /// <summary>Duración: 45 s, 12 min o 1 h 05 min.</summary>
    public static string Duracion(double segundos)
    {
        if (segundos < 60)
        {
            return Math.Round(segundos).ToString("0", CultureInfo.InvariantCulture) + " s";
        }
        int minutos = (int)Math.Round(segundos / 60);
        return minutos < 60 ? minutos + " min" : $"{minutos / 60} h {minutos % 60:00} min";
    }

    public static string Coordenada(decimal valor) => valor.ToString("0.000000", CultureInfo.InvariantCulture);

    public static string ValorO(string? valor) => string.IsNullOrWhiteSpace(valor) ? "-" : valor.Trim();
}
