using System.Xml.Linq;
using EurekaNube.Nucleo.Datos;
using Microsoft.EntityFrameworkCore;

namespace EurekaNube.Pruebas;

/// <summary>
/// Utilidades de las pruebas, como en TG.1.x: envía sobres SOAP al servidor desplegado, lee la
/// respuesta, cuenta los [OK]/[FALLA] y consulta la base (saldos y cuadre) con EF Core.
/// </summary>
public sealed class ClienteSoapPrueba
{
    public static string Url { get; set; } = "http://localhost:8196/";
    public const string Ns = "http://wservicios.controladores.monster.edu.ec/";
    public const string Clave = "MONSTER9";

    private static readonly HttpClient Http = new() { Timeout = TimeSpan.FromSeconds(90) };
    private int fallidas;

    public int Fallidas => fallidas;

    /// <summary>Una respuesta SOAP: el XML y la lectura de sus valores (sin importar el namespace).</summary>
    public sealed class Respuesta(string xml)
    {
        public string Xml { get; } = xml;
        private readonly XDocument? documento = Leer(xml);

        private static XDocument? Leer(string xml)
        {
            try
            {
                return XDocument.Parse(xml);
            }
            catch (System.Xml.XmlException)
            {
                return null;
            }
        }

        /// <summary>OK-000 en una respuesta exitosa o el código de ErrorServicio en un SOAP Fault.</summary>
        public string? Codigo => Valor("codigo");

        /// <summary>Primer elemento con ese nombre local, o null.</summary>
        public string? Valor(string nombre) => documento?.Descendants().FirstOrDefault(e => e.Name.LocalName == nombre)?.Value;

        /// <summary>Valor de un elemento dentro de otro: Valor("pago", "referencia").</summary>
        public string? Valor(string padre, string nombre) => documento?.Descendants()
            .FirstOrDefault(e => e.Name.LocalName == padre)?.Elements().FirstOrDefault(e => e.Name.LocalName == nombre)?.Value;

        public int Contar(string nombre) => documento?.Descendants().Count(e => e.Name.LocalName == nombre) ?? 0;

        /// <summary>Cantidad de hijos directos de la lista: Hijos("cuentas").</summary>
        public int Hijos(string lista) => documento?.Descendants().FirstOrDefault(e => e.Name.LocalName == lista)?.Elements().Count() ?? 0;

        public bool Contiene(string texto) => Xml.Contains(texto);
    }

    /// <summary>Envía una operación; parametros es el XML de los parámetros (heredan el namespace).</summary>
    public static Respuesta Enviar(string servicio, string operacion, string? token, string parametros = "")
    {
        string sobre = "<s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\"><s:Header>"
            + (token == null ? "" : "<token xmlns=\"" + Ns + "\">" + token + "</token>")
            + "</s:Header><s:Body><" + operacion + " xmlns=\"" + Ns + "\">" + parametros + "</" + operacion
            + "></s:Body></s:Envelope>";
        using var peticion = new HttpRequestMessage(HttpMethod.Post, Url + servicio + ".svc")
        {
            Content = new StringContent(sobre, System.Text.Encoding.UTF8, "text/xml")
        };
        peticion.Headers.Add("SOAPAction", "\"" + Ns + servicio + "/" + operacion + "\"");
        using HttpResponseMessage respuesta = Http.Send(peticion);
        return new Respuesta(respuesta.Content.ReadAsStringAsync().GetAwaiter().GetResult());
    }

    /// <summary>Elemento XML de un parámetro (con el texto escapado).</summary>
    public static string P(string nombre, object? valor) =>
        valor == null ? "" : new XElement(XName.Get(nombre, Ns), Convert.ToString(valor, System.Globalization.CultureInfo.InvariantCulture)).ToString();

    public static Respuesta Login(string tipo, string usuario, string clave = Clave) =>
        Enviar("AutenticacionWS", "iniciarSesion", null, P("tipo", tipo) + P("usuario", usuario) + P("clave", clave) + P("equipo", "Pruebas"));

    /// <summary>Inicia sesión y devuelve el token (null si falló).</summary>
    public static string? Token(string tipo, string usuario, string clave = Clave) => Login(tipo, usuario, clave).Valor("token");

    public void Comprobar(string descripcion, bool correcto)
    {
        if (!correcto)
        {
            Interlocked.Increment(ref fallidas);
        }
        Console.WriteLine((correcto ? "[OK]    " : "[FALLA] ") + descripcion);
    }

    /// <summary>Comprueba que la respuesta tenga ese código (OK-000 o el del error).</summary>
    public void Esperar(string descripcion, string esperado, Respuesta respuesta)
    {
        string? obtenido = respuesta.Codigo;
        Comprobar(descripcion + " -> " + (obtenido ?? Recortar(respuesta.Xml)), esperado == obtenido);
    }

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
