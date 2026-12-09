using System.Collections.Concurrent;
using System.Diagnostics;
using System.Text.RegularExpressions;
using EurekaNube.Nucleo.Datos;
using EurekaNube.Nucleo.Datos.Entidades;
using EurekaNube.Nucleo.Integracion;
using EurekaNube.Nucleo.Modelo;
using EurekaNube.Nucleo.Seguridad;
using Microsoft.EntityFrameworkCore;

namespace EurekaNube.Nucleo.Servicios;

public sealed record SaldosConvertidos(string MonedaDestino, List<SaldoConvertidoDto> Saldos, decimal Total, string? Advertencia);

/// <summary>
/// Conversión de monedas hecha en el servidor (RF-09, RF-10) con Frankfurter. La tasa se guarda 30
/// minutos; si la API no responde se usa la última tasa conocida con una advertencia, y sin tasa
/// previa responde EXT-001. Con monedas iguales no se llama a la API.
/// </summary>
public partial class ServicioConversion(IProveedorTasas proveedor, Func<DateTime> reloj)
{
    public static readonly TimeSpan VigenciaCache = TimeSpan.FromMinutes(30);

    private sealed record EnCache(TasaCambio Tasa, DateTime Obtenida);

    private sealed record Tasa(TasaCambio Valor, bool DesdeCache, string? Advertencia);

    /// <summary>Caché compartida por todas las peticiones del servidor.</summary>
    private static readonly ConcurrentDictionary<string, EnCache> Cache = new();

    public ServicioConversion() : this(new FrankfurterClient(), () => DateTime.UtcNow)
    {
    }

    [GeneratedRegex("^[A-Z]{3}$")]
    private static partial Regex FormatoMoneda();

    public ConversionDto Convertir(Sesion? sesion, decimal? importe, string? monedaOrigen, string? monedaDestino)
    {
        ServicioAutorizacion.Exigir(sesion, Rol.ADMINISTRADOR, Rol.CAJERO, Rol.CLIENTE);
        if (importe == null || importe < 0 || importe > Validacion.Maximo)
        {
            throw new ExcepcionServicio(CodigoError.Mov001);
        }
        string origen = Moneda(monedaOrigen);
        string destino = Moneda(monedaDestino);
        if (origen == destino)
        {
            return new ConversionDto
            {
                Importe = importe.Value, MonedaOrigen = origen, MonedaDestino = destino, Tasa = 1,
                FechaTasa = Formato.Fecha(DateOnly.FromDateTime(Reloj.Ahora)),
                ImporteConvertido = Formato.Importe(importe.Value), Proveedor = "Misma moneda"
            };
        }
        Tasa tasa = ObtenerTasa(origen, destino);
        return new ConversionDto
        {
            Importe = importe.Value, MonedaOrigen = origen, MonedaDestino = destino, Tasa = tasa.Valor.Tasa,
            FechaTasa = Formato.Fecha(tasa.Valor.Fecha), ImporteConvertido = Formato.Importe(importe.Value * tasa.Valor.Tasa),
            Proveedor = tasa.Valor.Proveedor, DesdeCache = tasa.DesdeCache, Advertencia = tasa.Advertencia
        };
    }

    /// <summary>
    /// RF-10 (cliente): el equivalente de sus cuentas activas en otra moneda. Si no hay tasa, los
    /// saldos se muestran igual, sin convertir, con una advertencia.
    /// </summary>
    public SaldosConvertidos ConvertirSaldos(Sesion? sesion, string? monedaDestino)
    {
        Sesion s = ServicioAutorizacion.Exigir(sesion, Rol.CLIENTE);
        string destino = Moneda(monedaDestino);
        List<Cuenta> cuentas = Transacciones.Consultar(ctx => ctx.Cuenta.AsNoTracking()
            .Where(c => c.ChrCliecodigo == s.CodigoCliente && c.VchCuenestado == Estados.Activo)
            .OrderBy(c => c.ChrCuencodigo).ToList());
        var saldos = new List<SaldoConvertidoDto>();
        decimal total = 0;
        string? advertencia = null;
        foreach (Cuenta cuenta in cuentas)
        {
            string origen = Monedas.Iso(cuenta.ChrMonecodigo);
            decimal? tasa = null;
            if (origen == destino)
            {
                tasa = 1;
            }
            else
            {
                try
                {
                    Tasa obtenida = ObtenerTasa(origen, destino);
                    tasa = obtenida.Valor.Tasa;
                    advertencia ??= obtenida.Advertencia;
                }
                catch (ExcepcionServicio e) when (e.Error != CodigoError.Cnv001)
                {
                    advertencia = $"No fue posible obtener la tasa {origen}→{destino}: se muestran los saldos sin convertir ({e.Codigo})";
                }
            }
            decimal? convertido = tasa == null ? null : Formato.Importe(cuenta.DecCuensaldo * tasa.Value);
            total += convertido ?? 0;
            saldos.Add(new SaldoConvertidoDto
            {
                Cuenta = cuenta.ChrCuencodigo, Moneda = origen, Saldo = cuenta.DecCuensaldo, MonedaDestino = destino,
                SaldoConvertido = convertido, Tasa = tasa
            });
        }
        return new SaldosConvertidos(destino, saldos, total, advertencia);
    }

    private Tasa ObtenerTasa(string origen, string destino)
    {
        string clave = origen + "→" + destino;
        Cache.TryGetValue(clave, out EnCache? guardada);
        DateTime ahora = reloj();
        if (guardada != null && guardada.Obtenida.Add(VigenciaCache) > ahora)
        {
            return new Tasa(guardada.Tasa, true, null);
        }
        try
        {
            TasaCambio nueva = proveedor.ObtenerTasa(origen, destino);
            Cache[clave] = new EnCache(nueva, ahora);
            return new Tasa(nueva, false, null);
        }
        catch (ExcepcionServicio e) when (guardada != null && e.Error == CodigoError.Ext001)
        {
            return new Tasa(guardada.Tasa, true,
                $"El servicio de tasas no respondió: se usa la tasa del {guardada.Tasa.Fecha:dd/MM/yyyy} ({CodigoError.Ext001.Codigo})");
        }
    }

    private static string Moneda(string? codigo)
    {
        string texto = codigo?.Trim().ToUpperInvariant() ?? "";
        return FormatoMoneda().IsMatch(texto) ? texto : throw new ExcepcionServicio(CodigoError.Cnv001);
    }

    /// <summary>Vacía la caché (solo para las pruebas).</summary>
    public static void LimpiarCache() => Cache.Clear();
}

public sealed record AgenciaMasConveniente(RecomendacionDto Recomendacion, List<AgenciaDistanciaDto> Comparacion, string? Advertencia);

/// <summary>
/// Agencias activas (RF-11), ruta con OSRM route (RF-12) y agencia más conveniente con OSRM table
/// (RF-13). Las agencias con coordenadas inválidas se excluyen y se registran en el log (MAP12).
/// </summary>
public class ServicioAgencia(IProveedorRutas rutas)
{
    public ServicioAgencia() : this(new OsrmClient())
    {
    }

    public List<AgenciaDto> ListarAgencias(Sesion? sesion)
    {
        ServicioAutorizacion.Exigir(sesion, Rol.ADMINISTRADOR, Rol.CAJERO, Rol.CLIENTE);
        return Validas().Select(ADto).ToList();
    }

    public RutaDto CalcularRuta(Sesion? sesion, string? codigoAgencia, decimal? latitud, decimal? longitud)
    {
        ServicioAutorizacion.Exigir(sesion, Rol.ADMINISTRADOR, Rol.CAJERO, Rol.CLIENTE);
        if (string.IsNullOrWhiteSpace(codigoAgencia) || Geo.ProblemaDeCoordenadas(latitud, longitud) != null)
        {
            throw new ExcepcionServicio(CodigoError.Data001);
        }
        string codigo = codigoAgencia.Trim().ToUpperInvariant();
        Agencias? agencia = Transacciones.Consultar(ctx => ctx.Agencias.AsNoTracking().FirstOrDefault(a => a.Codigo == codigo));
        if (agencia == null || agencia.Estado != Estados.AgenciaActiva || Geo.ProblemaDeCoordenadas(agencia.Latitud, agencia.Longitud) != null)
        {
            throw new ExcepcionServicio(CodigoError.Age001);
        }
        List<Alternativa> alternativas = rutas.Calcular((double)latitud!.Value, (double)longitud!.Value,
            (double)agencia.Latitud, (double)agencia.Longitud);
        int masRapida = 0;
        int masCorta = 0;
        for (int i = 1; i < alternativas.Count; i++)
        {
            if (alternativas[i].DuracionSegundos < alternativas[masRapida].DuracionSegundos)
            {
                masRapida = i;
            }
            if (alternativas[i].DistanciaMetros < alternativas[masCorta].DistanciaMetros)
            {
                masCorta = i;
            }
        }
        return new RutaDto
        {
            Agencia = ADto(agencia), LatitudOrigen = latitud.Value, LongitudOrigen = longitud.Value,
            Proveedor = rutas.Nombre, IndiceMasRapida = masRapida, IndiceMasCorta = masCorta,
            Alternativas = alternativas.Select(a => new AlternativaDto
            {
                DistanciaMetros = a.DistanciaMetros, DuracionSegundos = a.DuracionSegundos,
                Puntos = a.Puntos.Select(p => new PuntoDto { Latitud = p.Latitud, Longitud = p.Longitud }).ToList(),
                Pasos = a.Pasos.Select(p => new PasoDto { Instruccion = p.Instruccion, DistanciaMetros = p.DistanciaMetros }).ToList()
            }).ToList()
        };
    }

    /// <summary>
    /// La agencia activa a la que se llega en menos tiempo (OSRM table). Si OSRM no responde se usa
    /// la distancia en línea recta (Haversine, a 30 km/h) y se avisa en la advertencia.
    /// </summary>
    public AgenciaMasConveniente MasConveniente(Sesion? sesion, decimal? latitud, decimal? longitud)
    {
        ServicioAutorizacion.Exigir(sesion, Rol.ADMINISTRADOR, Rol.CAJERO, Rol.CLIENTE);
        if (Geo.ProblemaDeCoordenadas(latitud, longitud) != null)
        {
            throw new ExcepcionServicio(CodigoError.Data001);
        }
        double lat = (double)latitud!.Value;
        double lon = (double)longitud!.Value;
        List<Agencias> agencias = Validas();
        if (agencias.Count == 0)
        {
            throw new ExcepcionServicio(CodigoError.Age001);
        }
        List<Distancia> distancias;
        string metodo = "OSRM";
        string? advertencia = null;
        try
        {
            distancias = rutas.Tabla(lat, lon, agencias.Select(a => ((double)a.Latitud, (double)a.Longitud)).ToList());
        }
        catch (ExcepcionServicio e) when (e.Error == CodigoError.Ext002)
        {
            metodo = "LINEA_RECTA";
            advertencia = $"El servicio de rutas no respondió: se recomienda por distancia en línea recta ({CodigoError.Ext002.Codigo})";
            distancias = agencias.Select(a =>
            {
                double metros = Geo.Haversine(lat, lon, (double)a.Latitud, (double)a.Longitud);
                return new Distancia(metros, metros / Geo.VelocidadMetrosPorSegundo);
            }).ToList();
        }
        var orden = agencias.Zip(distancias).OrderBy(p => p.Second.DuracionSegundos).ToList();
        (Agencias mejor, Distancia d) = orden[0];
        return new AgenciaMasConveniente(
            new RecomendacionDto
            {
                Agencia = ADto(mejor), DistanciaMetros = Math.Round(d.DistanciaMetros, 1),
                DuracionSegundos = Math.Round(d.DuracionSegundos, 1), Metodo = metodo
            },
            orden.Select(p => new AgenciaDistanciaDto
            {
                Codigo = p.First.Codigo, Nombre = p.First.Nombre,
                DistanciaMetros = Math.Round(p.Second.DistanciaMetros, 1), DuracionSegundos = Math.Round(p.Second.DuracionSegundos, 1)
            }).ToList(),
            advertencia);
    }

    private static List<Agencias> Validas()
    {
        List<Agencias> activas = Transacciones.Consultar(ctx => ctx.Agencias.AsNoTracking()
            .Where(a => a.Estado == Estados.AgenciaActiva).OrderBy(a => a.Codigo).ToList());
        var validas = new List<Agencias>();
        foreach (Agencias agencia in activas)
        {
            string? problema = Geo.ProblemaDeCoordenadas(agencia.Latitud, agencia.Longitud);
            if (problema == null)
            {
                validas.Add(agencia);
            }
            else
            {
                Trace.TraceWarning("Agencia {0} excluida: {1}", agencia.Codigo, problema);
            }
        }
        return validas;
    }

    private static AgenciaDto ADto(Agencias a) => new()
    {
        Codigo = a.Codigo, Nombre = a.Nombre, Direccion = a.Direccion, Ciudad = a.Ciudad, Telefono = a.Telefono,
        Correo = a.Correo, Latitud = a.Latitud, Longitud = a.Longitud, Horario = a.Horario, Servicios = a.Servicios
    };
}
