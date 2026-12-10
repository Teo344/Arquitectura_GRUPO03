using System.Net.Http.Headers;
using System.Net.Http.Json;
using System.Text.Json;
using EurekaNube.Nucleo.Datos;
using Microsoft.EntityFrameworkCore;

namespace EurekaNube.Pruebas;

/// <summary>
/// Utilidades de las pruebas REST: envía JSON al servidor con Authorization: Bearer, lee la respuesta
/// (código HTTP y valores), cuenta los [OK]/[FALLA] y consulta la base (saldos y cuadre) con EF Core.
/// El código HTTP esperado de cada error se escribe aquí, sin reutilizar ManejadorErrores del
/// servidor, para que la prueba lo compruebe de verdad.
/// </summary>
public sealed class ClienteRestPrueba
{
    public static string Url { get; set; } = "http://localhost:8197/";
    public const string Clave = "MONSTER9";

    private static readonly HttpClient Http = new() { Timeout = TimeSpan.FromSeconds(90) };
    private int fallidas;

    public int Fallidas => fallidas;

    /// <summary>Una respuesta REST: el código HTTP, el texto y la lectura de sus valores.</summary>
    public sealed class Respuesta(int http, string texto)
    {
        public int Http { get; } = http;
        public string Texto { get; } = texto;
        private readonly JsonElement? raiz = Leer(texto);

        private static JsonElement? Leer(string texto)
        {
            try
            {
                return JsonDocument.Parse(texto).RootElement;
            }
            catch (JsonException)
            {
                return null;
            }
        }

        /// <summary>OK-000 en una respuesta exitosa o el código del error.</summary>
        public string? Codigo => raiz is { ValueKind: JsonValueKind.Object } r && r.TryGetProperty("codigo", out JsonElement c)
            ? c.GetString() : null;

        /// <summary>Primer campo con ese nombre, a cualquier nivel, o null.</summary>
        public string? Valor(string nombre) => Buscar(raiz, nombre) is { } e ? ComoTexto(e) : null;

        /// <summary>Campo de un objeto, o del primero de una lista: Valor("pago", "referencia").</summary>
        public string? Valor(string padre, string nombre)
        {
            JsonElement? e = Buscar(raiz, padre);
            if (e is { ValueKind: JsonValueKind.Array } lista)
            {
                e = lista.GetArrayLength() > 0 ? lista[0] : null;
            }
            return e is { ValueKind: JsonValueKind.Object } o && o.TryGetProperty(nombre, out JsonElement valor) ? ComoTexto(valor) : null;
        }

        /// <summary>Cantidad de elementos de la lista: Hijos("cuentas").</summary>
        public int Hijos(string lista) => Buscar(raiz, lista) is { ValueKind: JsonValueKind.Array } e ? e.GetArrayLength() : 0;

        public bool Contiene(string parte) => Texto.Contains(parte);

        private static string ComoTexto(JsonElement e) => e.ValueKind == JsonValueKind.String ? e.GetString()! : e.GetRawText();

        private static JsonElement? Buscar(JsonElement? desde, string nombre)
        {
            if (desde is not { } e)
            {
                return null;
            }
            if (e.ValueKind == JsonValueKind.Object)
            {
                if (e.TryGetProperty(nombre, out JsonElement directo))
                {
                    return directo;
                }
                return e.EnumerateObject().Select(p => Buscar(p.Value, nombre)).FirstOrDefault(x => x != null);
            }
            return e.ValueKind == JsonValueKind.Array
                ? e.EnumerateArray().Select(x => Buscar(x, nombre)).FirstOrDefault(x => x != null) : null;
        }
    }

    public static Respuesta Get(string? token, string ruta) => Enviar(HttpMethod.Get, token, ruta, null);

    /// <summary>cuerpo: un objeto anónimo con los nombres del contrato; null = sin cuerpo.</summary>
    public static Respuesta Post(string? token, string ruta, object? cuerpo = null) =>
        Enviar(HttpMethod.Post, token, ruta, cuerpo == null ? null : JsonContent.Create(cuerpo));

    public static Respuesta Put(string? token, string ruta, object? cuerpo = null) =>
        Enviar(HttpMethod.Put, token, ruta, cuerpo == null ? null : JsonContent.Create(cuerpo));

    /// <summary>Envía un texto cualquiera como application/json (para probar JSON mal formado).</summary>
    public static Respuesta PostTexto(string? token, string ruta, string texto) =>
        Enviar(HttpMethod.Post, token, ruta, new StringContent(texto, System.Text.Encoding.UTF8, "application/json"));

    public static Respuesta Enviar(HttpMethod metodo, string? token, string ruta, HttpContent? cuerpo)
    {
        using var peticion = new HttpRequestMessage(metodo, Url + "api/" + ruta) { Content = cuerpo };
        if (token != null)
        {
            peticion.Headers.Authorization = new AuthenticationHeaderValue("Bearer", token);
        }
        using HttpResponseMessage respuesta = Http.Send(peticion);
        return new Respuesta((int)respuesta.StatusCode, respuesta.Content.ReadAsStringAsync().GetAwaiter().GetResult());
    }

    /// <summary>Valor de un parámetro de la URL, codificado.</summary>
    public static string Q(object? valor) =>
        Uri.EscapeDataString(Convert.ToString(valor, System.Globalization.CultureInfo.InvariantCulture) ?? "");

    /// <summary>Número JSON a partir de un texto: N("12.34").</summary>
    public static decimal N(string valor) => decimal.Parse(valor, System.Globalization.CultureInfo.InvariantCulture);

    public static Respuesta Login(string tipo, string usuario, string clave = Clave) =>
        Post(null, "autenticacion/login", new { tipo, usuario, clave, equipo = "Pruebas" });

    /// <summary>Inicia sesión y devuelve el token (null si falló).</summary>
    public static string? Token(string tipo, string usuario, string clave = Clave) => Login(tipo, usuario, clave).Valor("token");

    /// <summary>Código HTTP que fija el contrato para cada código de la respuesta.</summary>
    public static int HttpEsperado(string codigo) => codigo switch
    {
        "OK-000" => 200,
        "AUTH-001" or "AUTH-002" or "AUTH-003" or "AUTH-004" => 401,
        "AUTH-005" => 403,
        "CTA-001" or "AGE-001" or "QR-001" or "HTTP-404" => 404,
        "HTTP-405" => 405,
        "QR-004" or "CLI-002" => 409,
        "EXT-001" or "EXT-002" => 503,
        "SYS-001" => 500,
        _ => 400
    };

    public void Comprobar(string descripcion, bool correcto)
    {
        if (!correcto)
        {
            Interlocked.Increment(ref fallidas);
        }
        Console.WriteLine((correcto ? "[OK]    " : "[FALLA] ") + descripcion);
    }

    /// <summary>Comprueba el código de la respuesta y el código HTTP que le corresponde.</summary>
    public void Esperar(string descripcion, string esperado, Respuesta respuesta) =>
        Comprobar($"{descripcion} -> {respuesta.Http} {respuesta.Codigo ?? Recortar(respuesta.Texto)}",
            respuesta.Codigo == esperado && respuesta.Http == HttpEsperado(esperado));

    private static string Recortar(string texto) => texto.Length > 160 ? texto[..160] : texto;

    // ------------------------------------------------------------------ Base de datos

    public static decimal Saldo(string cuenta) =>
        Transacciones.Consultar(ctx => ctx.Cuenta.AsNoTracking().Where(c => c.ChrCuencodigo == cuenta).Select(c => c.DecCuensaldo).Single());

    public static int Contar(string sql) =>
        Transacciones.Consultar(ctx => ctx.Database.SqlQueryRaw<int>(sql).AsEnumerable().First());

    /// <summary>Cuentas que no cuadran (saldo = suma de movimientos y contador = último movimiento).</summary>
    public static int CuentasDescuadradas() => Contar("""
        SELECT COUNT(*) AS Value FROM (
            SELECT c.chr_cuencodigo,
                   CASE WHEN c.dec_cuensaldo = COALESCE(SUM(CASE t.vch_tipoaccion WHEN 'INGRESO' THEN mv.dec_moviimporte
                        ELSE -mv.dec_moviimporte END), 0) THEN 1 ELSE 0 END AS ok_saldo,
                   CASE WHEN c.int_cuencontmov = COALESCE(MAX(mv.int_movinumero), 0) THEN 1 ELSE 0 END AS ok_contador
            FROM cuenta c
            LEFT JOIN movimiento mv ON mv.chr_cuencodigo = c.chr_cuencodigo
            LEFT JOIN tipomovimiento t ON t.chr_tipocodigo = mv.chr_tipocodigo
            GROUP BY c.chr_cuencodigo, c.dec_cuensaldo, c.int_cuencontmov) x
        WHERE x.ok_saldo = 0 OR x.ok_contador = 0
        """);

    /// <summary>Lanza las tareas a la vez (todas esperan la misma señal) y devuelve sus resultados.</summary>
    public static List<T> Simultaneas<T>(int cantidad, Func<int, T> tarea)
    {
        using var salida = new ManualResetEventSlim(false);
        Task<T>[] tareas = Enumerable.Range(0, cantidad)
            .Select(i => Task.Factory.StartNew(() => { salida.Wait(); return tarea(i); }, TaskCreationOptions.LongRunning))
            .ToArray();
        salida.Set();
        Task.WaitAll(tareas);
        return tareas.Select(t => t.Result).ToList();
    }
}
