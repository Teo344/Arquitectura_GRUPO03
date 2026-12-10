using System.Diagnostics;
using System.Globalization;
using System.Net;
using System.Text.Json;
using EurekaNube.Nucleo.Modelo;
using QRCoder;

namespace EurekaNube.Nucleo.Integracion;

/// <summary>Una tasa de cambio con su fecha y su proveedor.</summary>
public sealed record TasaCambio(string Origen, string Destino, decimal Tasa, DateOnly Fecha, string Proveedor);

/// <summary>Proveedor de tasas: Frankfurter en producción; uno caído o simulado en las pruebas.</summary>
public interface IProveedorTasas
{
    /// <summary>CNV-001 si la moneda no existe; EXT-001 si el servicio no responde.</summary>
    TasaCambio ObtenerTasa(string origen, string destino);
}

/// <summary>
/// Cliente HTTP compartido por las integraciones: una sola instancia reutiliza las conexiones y
/// renueva el DNS cada 5 minutos (lo que hace IHttpClientFactory, sin necesitar inyección).
/// </summary>
internal static class Http
{
    public static readonly HttpClient Cliente = new(new SocketsHttpHandler
    {
        ConnectTimeout = TimeSpan.FromSeconds(10),
        PooledConnectionLifetime = TimeSpan.FromMinutes(5)
    })
    {
        Timeout = TimeSpan.FromSeconds(15)
    };

    static Http()
    {
        Cliente.DefaultRequestHeaders.UserAgent.ParseAdd("EurekaBankNube/2.0");
        Cliente.DefaultRequestHeaders.Accept.ParseAdd("application/json");
    }
}

/// <summary>
/// Frankfurter v2 (api.frankfurter.dev), que incluye soles (PEN). Timeouts de 10 s (conexión) y
/// 15 s (respuesta). 404/422 = moneda no admitida (CNV-001); cualquier otra falla = EXT-001.
/// </summary>
public sealed class FrankfurterClient(string urlBase = FrankfurterClient.UrlBase) : IProveedorTasas
{
    public const string UrlBase = "https://api.frankfurter.dev/v2/rate/";
    public const string Proveedor = "Frankfurter (api.frankfurter.dev)";

    private readonly string urlBase = urlBase.EndsWith('/') ? urlBase : urlBase + "/";

    public TasaCambio ObtenerTasa(string origen, string destino)
    {
        try
        {
            using HttpResponseMessage respuesta = Http.Cliente.GetAsync(urlBase + origen + "/" + destino)
                .GetAwaiter().GetResult();
            if (respuesta.StatusCode is HttpStatusCode.NotFound or HttpStatusCode.UnprocessableEntity)
            {
                throw new ExcepcionServicio(CodigoError.Cnv001);
            }
            if (respuesta.StatusCode != HttpStatusCode.OK)
            {
                Trace.TraceWarning("Frankfurter respondió {0}", (int)respuesta.StatusCode);
                throw new ExcepcionServicio(CodigoError.Ext001);
            }
            using JsonDocument json = JsonDocument.Parse(respuesta.Content.ReadAsStringAsync().GetAwaiter().GetResult());
            decimal tasa = json.RootElement.GetProperty("rate").GetDecimal();
            DateOnly fecha = DateOnly.Parse(json.RootElement.GetProperty("date").GetString()!, CultureInfo.InvariantCulture);
            return new TasaCambio(origen, destino, tasa, fecha, Proveedor);
        }
        catch (ExcepcionServicio)
        {
            throw;
        }
        catch (Exception e)
        {
            Trace.TraceWarning("Frankfurter no disponible: {0}", e.Message);
            throw new ExcepcionServicio(CodigoError.Ext001, e);
        }
    }
}

/// <summary>Una ruta alternativa de OSRM con su geometría y sus pasos en español.</summary>
public sealed record Alternativa(double DistanciaMetros, double DuracionSegundos,
    List<(double Latitud, double Longitud)> Puntos, List<(string Instruccion, double DistanciaMetros)> Pasos);

/// <summary>Distancia y duración desde el origen hasta un destino (OSRM table).</summary>
public sealed record Distancia(double DistanciaMetros, double DuracionSegundos);

/// <summary>Proveedor de rutas: OSRM en producción; uno caído en las pruebas.</summary>
public interface IProveedorRutas
{
    string Nombre { get; }

    /// <summary>Alternativas de ruta (RF-12). EXT-002 si el servicio no responde.</summary>
    List<Alternativa> Calcular(double latOrigen, double lonOrigen, double latDestino, double lonDestino);

    /// <summary>Distancia y duración a cada destino, en el mismo orden (RF-13). EXT-002 si falla.</summary>
    List<Distancia> Tabla(double latOrigen, double lonOrigen, IReadOnlyList<(double Latitud, double Longitud)> destinos);
}

/// <summary>
/// OSRM (router.project-osrm.org): route con alternativas y pasos (overview=simplified) y table
/// para la agencia más conveniente. OSRM recibe las coordenadas como longitud,latitud.
/// </summary>
public sealed class OsrmClient(string urlBase = OsrmClient.UrlBase) : IProveedorRutas
{
    public const string UrlBase = "https://router.project-osrm.org/";

    private static readonly Dictionary<string, string> Giros = new()
    {
        ["left"] = "a la izquierda", ["right"] = "a la derecha", ["slight left"] = "levemente a la izquierda",
        ["slight right"] = "levemente a la derecha", ["sharp left"] = "cerrado a la izquierda",
        ["sharp right"] = "cerrado a la derecha", ["straight"] = "recto", ["uturn"] = "en U"
    };

    private readonly string urlBase = urlBase.EndsWith('/') ? urlBase : urlBase + "/";

    public string Nombre => "OSRM (router.project-osrm.org)";

    public List<Alternativa> Calcular(double latOrigen, double lonOrigen, double latDestino, double lonDestino)
    {
        string url = string.Format(CultureInfo.InvariantCulture,
            "{0}route/v1/driving/{1:F6},{2:F6};{3:F6},{4:F6}?alternatives=true&steps=true&overview=simplified&geometries=geojson",
            urlBase, lonOrigen, latOrigen, lonDestino, latDestino);
        using JsonDocument json = Consultar(url);
        var alternativas = new List<Alternativa>();
        foreach (JsonElement ruta in json.RootElement.GetProperty("routes").EnumerateArray())
        {
            var puntos = ruta.GetProperty("geometry").GetProperty("coordinates").EnumerateArray()
                .Select(par => (par[1].GetDouble(), par[0].GetDouble())).ToList();
            var pasos = new List<(string, double)>();
            foreach (JsonElement tramo in ruta.GetProperty("legs").EnumerateArray())
            {
                foreach (JsonElement paso in tramo.GetProperty("steps").EnumerateArray())
                {
                    pasos.Add((Instruccion(paso), paso.GetProperty("distance").GetDouble()));
                }
            }
            alternativas.Add(new Alternativa(ruta.GetProperty("distance").GetDouble(),
                ruta.GetProperty("duration").GetDouble(), puntos, pasos));
        }
        if (alternativas.Count == 0)
        {
            throw new ExcepcionServicio(CodigoError.Ext002);
        }
        return alternativas;
    }

    public List<Distancia> Tabla(double latOrigen, double lonOrigen, IReadOnlyList<(double Latitud, double Longitud)> destinos)
    {
        IEnumerable<string> coordenadas = new[] { (latOrigen, lonOrigen) }.Concat(destinos)
            .Select(c => string.Format(CultureInfo.InvariantCulture, "{0:F6},{1:F6}", c.Item2, c.Item1));
        string url = urlBase + "table/v1/driving/" + string.Join(";", coordenadas)
            + "?sources=0&annotations=duration,distance";
        using JsonDocument json = Consultar(url);
        JsonElement duraciones = json.RootElement.GetProperty("durations")[0];
        JsonElement distancias = json.RootElement.GetProperty("distances")[0];
        var resultado = new List<Distancia>();
        for (int i = 1; i <= destinos.Count; i++)
        {
            if (duraciones[i].ValueKind != JsonValueKind.Number || distancias[i].ValueKind != JsonValueKind.Number)
            {
                throw new ExcepcionServicio(CodigoError.Ext002);
            }
            resultado.Add(new Distancia(distancias[i].GetDouble(), duraciones[i].GetDouble()));
        }
        return resultado;
    }

    private static JsonDocument Consultar(string url)
    {
        try
        {
            using HttpResponseMessage respuesta = Http.Cliente.GetAsync(url).GetAwaiter().GetResult();
            JsonDocument json = JsonDocument.Parse(respuesta.Content.ReadAsStringAsync().GetAwaiter().GetResult());
            if (respuesta.StatusCode != HttpStatusCode.OK || json.RootElement.GetProperty("code").GetString() != "Ok")
            {
                Trace.TraceWarning("OSRM respondió {0}", (int)respuesta.StatusCode);
                json.Dispose();
                throw new ExcepcionServicio(CodigoError.Ext002);
            }
            return json;
        }
        catch (ExcepcionServicio)
        {
            throw;
        }
        catch (Exception e)
        {
            Trace.TraceWarning("OSRM no disponible: {0}", e.Message);
            throw new ExcepcionServicio(CodigoError.Ext002, e);
        }
    }

    /// <summary>Traduce una maniobra de OSRM a una indicación en español.</summary>
    internal static string Instruccion(JsonElement paso)
    {
        JsonElement maniobra = paso.GetProperty("maneuver");
        string tipo = maniobra.TryGetProperty("type", out JsonElement t) ? t.GetString() ?? "" : "";
        string modificador = maniobra.TryGetProperty("modifier", out JsonElement m) ? m.GetString() ?? "" : "";
        string via = paso.TryGetProperty("name", out JsonElement n) ? n.GetString() ?? "" : "";
        string giro = Giros.GetValueOrDefault(modificador, "");
        string conGiro(string texto) => giro.Length == 0 ? texto : texto + " " + giro;
        string texto = tipo switch
        {
            "depart" => conGiro("Sal"),
            "arrive" => "Llegaste a la agencia",
            "roundabout" or "rotary" => "En la redondel, toma la salida"
                + (maniobra.TryGetProperty("exit", out JsonElement salida) ? " " + salida.GetInt32() : ""),
            "merge" => conGiro("Incorpórate"),
            "fork" => conGiro("En la bifurcación, mantente"),
            "continue" or "new name" => conGiro("Continúa"),
            "end of road" => conGiro("Al final de la vía, gira"),
            _ => conGiro("Gira")
        };
        return string.IsNullOrWhiteSpace(via) || tipo == "arrive" ? texto : texto + " en " + via;
    }
}

/// <summary>Distancia en línea recta (Haversine): el respaldo cuando OSRM no responde.</summary>
public static class Geo
{
    /// <summary>Velocidad promedio supuesta en la ciudad para estimar la duración: 30 km/h.</summary>
    public const double VelocidadMetrosPorSegundo = 30_000.0 / 3600.0;

    public static double Haversine(double lat1, double lon1, double lat2, double lon2)
    {
        const double radioTierra = 6_371_000;
        double dLat = (lat2 - lat1) * Math.PI / 180;
        double dLon = (lon2 - lon1) * Math.PI / 180;
        double a = Math.Pow(Math.Sin(dLat / 2), 2)
            + Math.Cos(lat1 * Math.PI / 180) * Math.Cos(lat2 * Math.PI / 180) * Math.Pow(Math.Sin(dLon / 2), 2);
        return 2 * radioTierra * Math.Asin(Math.Sqrt(a));
    }

    /// <summary>null si las coordenadas sirven; si no, el motivo (para el log).</summary>
    public static string? ProblemaDeCoordenadas(decimal? latitud, decimal? longitud)
    {
        if (latitud == null || longitud == null)
        {
            return "sin coordenadas";
        }
        if (Math.Abs(latitud.Value) > 90)
        {
            return "latitud fuera de [-90, 90]";
        }
        if (Math.Abs(longitud.Value) > 180)
        {
            return "longitud fuera de [-180, 180]";
        }
        return latitud == 0 && longitud == 0 ? "coordenadas (0, 0) sin completar" : null;
    }
}

/// <summary>Imagen del QR con QRCoder: PNG en base64, de hasta 300×300 (módulos de píxeles enteros; un cobro normal sale de 270×270).</summary>
public static class GeneradorQR
{
    public static string PngBase64(string contenido)
    {
        using var generador = new QRCodeGenerator();
        using QRCodeData datos = generador.CreateQrCode(contenido, QRCodeGenerator.ECCLevel.M);
        var png = new PngByteQRCode(datos);
        int modulos = datos.ModuleMatrix.Count;
        int pixelesPorModulo = Math.Max(1, 300 / modulos);
        return Convert.ToBase64String(png.GetGraphic(pixelesPorModulo));
    }
}
