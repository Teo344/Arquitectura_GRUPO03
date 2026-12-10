using System;
using System.Globalization;

namespace ec.edu.monster.vista
{
    /// <summary>Formato de datos para mostrar, igual que en los clientes anteriores (importe, hora, fecha, rutas y tasas).</summary>
    public static class Formato
    {
        /// <summary>Importe con separador de miles y dos decimales: 6,900.00</summary>
        public static string Importe(decimal? importe)
        {
            return importe == null ? "-" : decimal.Round(importe.Value, 2, MidpointRounding.AwayFromZero)
                .ToString("#,##0.00", CultureInfo.InvariantCulture);
        }

        /// <summary>Importe con su moneda: 15.75 USD</summary>
        public static string Importe(decimal? importe, string? moneda)
        {
            return importe == null ? "-" : Importe(importe) + (string.IsNullOrWhiteSpace(moneda) ? "" : " " + moneda);
        }

        /// <summary>Hora local (HH:mm) de una fecha ISO-8601, por ejemplo 2026-12-09T20:03:25-05:00.</summary>
        public static string HoraLocal(string? iso)
        {
            if (DateTimeOffset.TryParse(iso, CultureInfo.InvariantCulture, DateTimeStyles.AssumeLocal, out DateTimeOffset fecha))
            {
                return fecha.ToLocalTime().ToString("HH:mm", CultureInfo.InvariantCulture);
            }
            return "-";
        }

        /// <summary>Fecha ISO del servidor (2026-11-30T10:15:00) para leer: 2026-11-30 10:15:00</summary>
        public static string Fecha(string? iso)
        {
            return string.IsNullOrWhiteSpace(iso) ? "-" : iso.Replace('T', ' ');
        }

        public static string ValorO(string? valor)
        {
            return string.IsNullOrWhiteSpace(valor) ? "-" : valor.Trim();
        }

        /// <summary>Distancia de una ruta: 850 m o 3.4 km</summary>
        public static string Distancia(double metros)
        {
            if (metros < 1000)
            {
                return Math.Round(metros).ToString(CultureInfo.InvariantCulture) + " m";
            }
            return (metros / 1000).ToString("#,##0.0", CultureInfo.InvariantCulture) + " km";
        }

        /// <summary>Duración de una ruta: 12 min o 1 h 05 min</summary>
        public static string Duracion(double segundos)
        {
            long minutos = Math.Max(1, (long)Math.Round(segundos / 60));
            if (minutos < 60)
            {
                return minutos + " min";
            }
            return (minutos / 60) + " h " + (minutos % 60).ToString("00", CultureInfo.InvariantCulture) + " min";
        }

        /// <summary>Tasa de cambio con hasta seis decimales: 3.712345</summary>
        public static string Tasa(decimal? tasa)
        {
            return tasa == null ? "-" : tasa.Value.ToString("#,##0.######", CultureInfo.InvariantCulture);
        }

        /// <summary>Coordenada con seis decimales y punto: -0.180700</summary>
        public static string Coordenada(decimal? valor)
        {
            return valor == null ? "" : valor.Value.ToString("0.######", CultureInfo.InvariantCulture);
        }
    }
}
