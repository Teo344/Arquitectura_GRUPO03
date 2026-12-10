using System.Data;
using System.Diagnostics;
using EurekaNube.Nucleo.Modelo;
using Microsoft.Data.SqlClient;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Storage;
using Microsoft.Extensions.Configuration;

namespace EurekaNube.Nucleo.Datos;

/// <summary>
/// Configuración del núcleo. La carga el programa que lo usa (servidor SOAP, servidor REST o las
/// pruebas) con <see cref="Cargar"/>: lee conexion.json (no se sube al repositorio) y
/// appsettings.json de su carpeta, y las variables de entorno (en la EC2:
/// ConnectionStrings__Eureka y Qr__UrlBase), que tienen prioridad.
/// </summary>
public static class ConfiguracionNucleo
{
    public static string CadenaConexion { get; set; } = "";

    /// <summary>Base del contenido del QR: &lt;UrlBaseQr&gt;/PagosQR/Resolver/&lt;token&gt;.</summary>
    public static string UrlBaseQr { get; set; } = "http://localhost:8198";

    /// <summary>
    /// Otras webs de EurekaBank cuyos QR también se aceptan (Qr:UrlsAceptadas). TG.2.2 y TG.2.4
    /// comparten la base pero tienen webs distintas: un cobro generado en una se lee en la otra.
    /// </summary>
    public static IReadOnlyList<string> UrlsQrAceptadas { get; set; } = [];

    public static int MinutosSesion { get; set; } = 30;

    public static void Cargar(string carpeta)
    {
        IConfiguration configuracion = new ConfigurationBuilder()
            .SetBasePath(carpeta)
            .AddJsonFile("appsettings.json", optional: true)
            .AddJsonFile("conexion.json", optional: true)
            .AddEnvironmentVariables()
            .Build();
        CadenaConexion = configuracion.GetConnectionString("Eureka") ?? "";
        UrlBaseQr = (configuracion["Qr:UrlBase"] ?? UrlBaseQr).TrimEnd('/');
        UrlsQrAceptadas = configuracion.GetSection("Qr:UrlsAceptadas").GetChildren()
            .Select(c => c.Value?.Trim().TrimEnd('/') ?? "").Where(u => u.Length > 0).ToList();
        MinutosSesion = int.TryParse(configuracion["Sesion:Minutos"], out int minutos) ? minutos : MinutosSesion;
        if (string.IsNullOrWhiteSpace(CadenaConexion))
        {
            Trace.TraceError("Falta ConnectionStrings:Eureka en conexion.json o en las variables de entorno");
        }
    }
}

/// <summary>
/// Crea un EurekaBankContext por operación (EF Core Database First sobre la base de RDS). El pool
/// de conexiones lo maneja SqlClient: Max Pool Size y Connect Timeout van en la cadena.
/// </summary>
public static class Contexto
{
    public static EurekaBankContext Crear()
    {
        if (string.IsNullOrWhiteSpace(ConfiguracionNucleo.CadenaConexion))
        {
            throw new ExcepcionServicio(CodigoError.Sys001);
        }
        DbContextOptions<EurekaBankContext> opciones = new DbContextOptionsBuilder<EurekaBankContext>()
            .UseSqlServer(ConfiguracionNucleo.CadenaConexion)
            .Options;
        return new EurekaBankContext(opciones);
    }
}

/// <summary>
/// Ejecuta una operación del núcleo y traduce los errores: una ExcepcionServicio sale tal cual y
/// cualquier error de la base (SqlException, DbUpdateException, sin conexión) sale como SYS-001.
/// </summary>
public static class Transacciones
{
    /// <summary>Consulta sin transacción explícita.</summary>
    public static T Consultar<T>(Func<EurekaBankContext, T> consulta)
    {
        try
        {
            using EurekaBankContext ctx = Contexto.Crear();
            return consulta(ctx);
        }
        catch (ExcepcionServicio)
        {
            throw;
        }
        catch (Exception e) when (EsErrorDeBase(e))
        {
            Trace.TraceError("Error de base de datos: {0}", e.Message);
            throw new ExcepcionServicio(CodigoError.Sys001, e);
        }
    }

    /// <summary>
    /// Operación ACID: una transacción ReadCommitted; los bloqueos de filas se piden con
    /// WITH (UPDLOCK, ROWLOCK). Ante cualquier error se revierte todo.
    /// </summary>
    public static T EnTransaccion<T>(Func<EurekaBankContext, T> operacion)
    {
        try
        {
            using EurekaBankContext ctx = Contexto.Crear();
            using IDbContextTransaction tx = ctx.Database.BeginTransaction(IsolationLevel.ReadCommitted);
            try
            {
                T resultado = operacion(ctx);
                ctx.SaveChanges();
                tx.Commit();
                return resultado;
            }
            catch
            {
                Revertir(tx);
                throw;
            }
        }
        catch (ExcepcionServicio)
        {
            throw;
        }
        catch (Exception e)
        {
            Trace.TraceError("Transacción revertida por un error del sistema: {0}", e);
            throw new ExcepcionServicio(CodigoError.Sys001, e);
        }
    }

    /// <summary>true si el error es una violación de un índice único (2601/2627).</summary>
    public static bool EsDuplicado(Exception e)
    {
        for (Exception? actual = e; actual != null; actual = actual.InnerException)
        {
            if (actual is SqlException sql && (sql.Number == 2601 || sql.Number == 2627))
            {
                return true;
            }
            if (actual is ExcepcionServicio servicio && servicio.InnerException != null && EsDuplicado(servicio.InnerException))
            {
                return true;
            }
        }
        return false;
    }

    private static bool EsErrorDeBase(Exception e) =>
        e is SqlException || e is DbUpdateException || e is InvalidOperationException || e is TimeoutException;

    private static void Revertir(IDbContextTransaction tx)
    {
        try
        {
            tx.Rollback();
        }
        catch (Exception e)
        {
            Trace.TraceError("No se pudo revertir la transacción: {0}", e.Message);
        }
    }
}
