using System.Collections.Concurrent;
using System.Diagnostics;
using System.Security.Cryptography;
using System.Text;
using EurekaNube.Nucleo.Datos;
using EurekaNube.Nucleo.Modelo;

namespace EurekaNube.Nucleo.Seguridad;

/// <summary>
/// Datos de la sesión que guarda el token. CodigoEmpleado es el empleado que registra los
/// movimientos: el de ventanilla, o 9999 (Internet) en la banca en línea. LogId es 0 para un
/// cliente (logsession es solo de empleados).
/// </summary>
public sealed record Sesion(string CodigoEmpleado, string Usuario, string Nombre, string? CodigoSucursal,
    string? Sucursal, int LogId, Rol Rol, string? CodigoCliente)
{
    public const string EmpleadoInternet = "9999";
}

public sealed record TokenEmitido(string Token, DateTime ExpiraEn);

/// <summary>
/// Tokens en memoria (RNF-007): caducan tras <see cref="ConfiguracionNucleo.MinutosSesion"/>
/// minutos sin uso y se renuevan con cada operación. Al caducar o cerrar la sesión de un empleado
/// se registra la salida en logsession.
/// </summary>
public sealed class GestorToken
{
    public static readonly GestorToken Instancia = new();

    private sealed class Entrada(Sesion sesion, DateTime ultimoAcceso)
    {
        public Sesion Sesion { get; } = sesion;
        private long ticks = ultimoAcceso.Ticks;

        public DateTime UltimoAcceso
        {
            get => new(Interlocked.Read(ref ticks), DateTimeKind.Utc);
            set => Interlocked.Exchange(ref ticks, value.Ticks);
        }
    }

    private readonly ConcurrentDictionary<string, Entrada> sesiones = new();

    private GestorToken()
    {
    }

    private static int Minutos => ConfiguracionNucleo.MinutosSesion;

    public TokenEmitido Generar(Sesion sesion)
    {
        DateTime ahora = DateTime.UtcNow;
        PurgarVencidas(ahora);
        string token = Guid.NewGuid().ToString();
        sesiones[token] = new Entrada(sesion, ahora);
        return new TokenEmitido(token, ahora.AddMinutes(Minutos));
    }

    /// <summary>Devuelve la sesión del token y renueva su vigencia; AUTH-003 si no sirve.</summary>
    public Sesion Validar(string? token)
    {
        Entrada entrada = Vigente(token);
        entrada.UltimoAcceso = DateTime.UtcNow;
        return entrada.Sesion;
    }

    public Sesion Invalidar(string? token)
    {
        Entrada entrada = Vigente(token);
        sesiones.TryRemove(token!.Trim(), out _);
        return entrada.Sesion;
    }

    private Entrada Vigente(string? token)
    {
        if (string.IsNullOrWhiteSpace(token) || !sesiones.TryGetValue(token.Trim(), out Entrada? entrada))
        {
            throw new ExcepcionServicio(CodigoError.Auth003);
        }
        if (Vencida(entrada, DateTime.UtcNow))
        {
            if (sesiones.TryRemove(new KeyValuePair<string, Entrada>(token.Trim(), entrada)))
            {
                RegistrarSalida(entrada);
            }
            throw new ExcepcionServicio(CodigoError.Auth003);
        }
        return entrada;
    }

    private void PurgarVencidas(DateTime ahora)
    {
        foreach (KeyValuePair<string, Entrada> par in sesiones)
        {
            if (Vencida(par.Value, ahora) && sesiones.TryRemove(par))
            {
                RegistrarSalida(par.Value);
            }
        }
    }

    private static bool Vencida(Entrada entrada, DateTime ahora) => entrada.UltimoAcceso.AddMinutes(Minutos) < ahora;

    private static void RegistrarSalida(Entrada entrada)
    {
        if (entrada.Sesion.LogId <= 0)
        {
            return;
        }
        try
        {
            RegistroSesion.RegistrarSalida(entrada.Sesion.LogId, Reloj.DesdeUtc(entrada.UltimoAcceso).AddMinutes(Minutos));
        }
        catch (ExcepcionServicio)
        {
            Trace.TraceWarning("No se pudo registrar la salida de la sesión {0}", entrada.Sesion.LogId);
        }
    }
}

/// <summary>Ingreso y salida de los empleados en logsession (RF-01, RF-02).</summary>
public static class RegistroSesion
{
    public static int RegistrarIngreso(EurekaBankContext ctx, string codigoEmpleado, string? ip, string? equipo)
    {
        var registro = new Datos.Entidades.Logsession
        {
            ChrEmplcodigo = codigoEmpleado,
            DttLogingreso = Reloj.Ahora,
            VchLogip = Recortar(ip, 45) ?? "NONE",
            VchLoghostname = Recortar(equipo, 100) ?? "NONE"
        };
        ctx.Logsession.Add(registro);
        ctx.SaveChanges();
        return registro.IntLogid;
    }

    public static void RegistrarSalida(int logId, DateTime salida)
    {
        Transacciones.Consultar(ctx =>
        {
            Datos.Entidades.Logsession? registro = ctx.Logsession.Find(logId);
            if (registro != null && registro.DttLogsalida == null)
            {
                registro.DttLogsalida = salida;
                ctx.SaveChanges();
            }
            return 0;
        });
    }

    private static string? Recortar(string? texto, int maximo)
    {
        if (string.IsNullOrWhiteSpace(texto))
        {
            return null;
        }
        string limpio = texto.Trim();
        return limpio.Length <= maximo ? limpio : limpio[..maximo];
    }
}

/// <summary>Hashes de las claves: SHA-256 para los empleados (tabla usuario) y BCrypt para los clientes.</summary>
public static class UtilHash
{
    /// <summary>Hash de una clave que no existe, para gastar el mismo tiempo con un usuario inexistente.</summary>
    private const string HashFicticio = "$2a$10$aI1g6fhE0HH9KtNThKnry.isvI7xeUkNUVxF4HaSchLgUP6lmMZ3W";

    public static string Sha256(string texto)
    {
        byte[] hash = SHA256.HashData(Encoding.UTF8.GetBytes(texto));
        return Convert.ToHexString(hash).ToLowerInvariant();
    }

    public static string BCryptHash(string clave) => BCrypt.Net.BCrypt.HashPassword(clave, 10);

    /// <summary>Compara con BCrypt; con hash null compara contra uno ficticio y devuelve false.</summary>
    public static bool BCryptVerificar(string clave, string? hash)
    {
        try
        {
            bool correcta = BCrypt.Net.BCrypt.Verify(clave, hash ?? HashFicticio);
            return hash != null && correcta;
        }
        catch (BCrypt.Net.SaltParseException)
        {
            return false;
        }
    }
}

/// <summary>
/// Autorización en el servidor (el taller lo exige: ocultar un botón no basta). Cada operación del
/// núcleo llama a <see cref="Exigir"/> antes de hacer nada.
/// </summary>
public static class ServicioAutorizacion
{
    /// <summary>AUTH-003 sin sesión; AUTH-005 si el rol de la sesión no está entre los permitidos.</summary>
    public static Sesion Exigir(Sesion? sesion, params Rol[] permitidos)
    {
        if (sesion == null)
        {
            throw new ExcepcionServicio(CodigoError.Auth003);
        }
        if (!permitidos.Contains(sesion.Rol))
        {
            throw new ExcepcionServicio(CodigoError.Auth005);
        }
        return sesion;
    }

    /// <summary>
    /// Un cliente solo ve lo suyo: si el dueño no es él, CTA-001 (lo mismo que un recurso
    /// inexistente, para no revelar qué existe). Los empleados pasan.
    /// </summary>
    public static void ExigirPropio(Sesion sesion, string? codigoClienteDueno)
    {
        if (sesion.Rol == Rol.CLIENTE && sesion.CodigoCliente != codigoClienteDueno)
        {
            throw new ExcepcionServicio(CodigoError.Cta001);
        }
    }
}
