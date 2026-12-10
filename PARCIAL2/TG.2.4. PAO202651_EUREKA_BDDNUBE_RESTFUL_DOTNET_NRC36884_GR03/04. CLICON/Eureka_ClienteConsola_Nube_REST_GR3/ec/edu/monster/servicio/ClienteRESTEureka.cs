using System.Globalization;
using System.Net.Http.Headers;
using System.Net.Http.Json;
using System.Text.Json;
using System.Text.Json.Serialization;
using ec.edu.monster.modelo;
using Microsoft.Extensions.Configuration;

namespace ec.edu.monster.servicio;

/// <summary>
/// Única capa que conoce HTTP y JSON: llama a las rutas de WS_EUREKA_NUBE_DOTNET_REST (/api), envía el
/// token en Authorization: Bearer, convierte las respuestas en datos del modelo y cada error JSON
/// {estado, codigo, mensaje} en ErrorServicioModelo con su código (AUTH-005, QR-004…). Tiene los
/// mismos métodos que ClienteWSEureka de la consola SOAP: los controladores y las vistas no cambian.
/// </summary>
public class ClienteRESTEureka
{
    private const string EstadoOk = "OK";
    private const string SesionInvalida = "AUTH-003";

    // camelCase al enviar y sin distinguir mayúsculas al leer, como el JSON del servidor
    private static readonly JsonSerializerOptions Json = new(JsonSerializerDefaults.Web)
    {
        DefaultIgnoreCondition = JsonIgnoreCondition.WhenWritingNull
    };

    // Un solo HttpClient reutiliza las conexiones; no sigue redirecciones para no enviar el token a otro host.
    // OSRM y Frankfurter se consultan en el servidor: una ruta puede tardar varios segundos.
    private static readonly HttpClient Http = new(new SocketsHttpHandler
    {
        ConnectTimeout = TimeSpan.FromSeconds(8),
        PooledConnectionLifetime = TimeSpan.FromMinutes(2),
        AllowAutoRedirect = false
    })
    {
        Timeout = TimeSpan.FromSeconds(30)
    };

    private readonly string baseUrl;

    public SesionModelo? Sesion { get; private set; }

    public string EndpointActivo => baseUrl;

    public ClienteRESTEureka(string? url = null)
    {
        baseUrl = Normalizar(url ?? UrlConfigurada());
    }

    /// <summary>Servidor:Url de appsettings.json (RNF-010); --url y Eureka_Servidor__Url tienen prioridad.</summary>
    private static string? UrlConfigurada() => Environment.GetEnvironmentVariable("Eureka_Servidor__Url")
        ?? new ConfigurationBuilder().SetBasePath(AppContext.BaseDirectory)
            .AddJsonFile("appsettings.json", optional: true).Build()["Servidor:Url"];

    /// <summary>Acepta la URL del servidor con o sin /api al final.</summary>
    private static string Normalizar(string? url)
    {
        if (string.IsNullOrWhiteSpace(url))
        {
            throw new ArgumentException("La URL del servidor (Servidor:Url en appsettings.json) es obligatoria.");
        }
        string normalizada = url.Trim().TrimEnd('/');
        if (!Uri.TryCreate(normalizada, UriKind.Absolute, out Uri? direccion)
            || (direccion.Scheme != Uri.UriSchemeHttp && direccion.Scheme != Uri.UriSchemeHttps))
        {
            throw new ArgumentException("La URL del servidor debe usar HTTP o HTTPS.");
        }
        return normalizada.EndsWith("/api", StringComparison.OrdinalIgnoreCase) ? normalizada : normalizada + "/api";
    }

    // ------------------------------------------------------------------ Autenticación (RF-01, RF-02)

    public SesionModelo IniciarSesion(TipoUsuario tipo, string usuario, string clave)
    {
        Sesion = null;
        RespuestaDto r = Enviar(HttpMethod.Post, "/autenticacion/login", new
        {
            tipo = tipo == TipoUsuario.Cliente ? "CLIENTE" : "EMPLEADO", usuario, clave, equipo = Environment.MachineName
        }, null);
        if (string.IsNullOrWhiteSpace(r.Token) || string.IsNullOrWhiteSpace(r.Rol)
            || !DateTimeOffset.TryParse(r.ExpiraEn, CultureInfo.InvariantCulture, DateTimeStyles.RoundtripKind, out DateTimeOffset expira))
        {
            throw new ErrorServicioModelo(null, "El servidor devolvio una sesion invalida.");
        }
        Sesion = new SesionModelo(r.Token, expira, r.Rol, r.CodigoCliente, r.CodigoEmpleado, r.NombreEmpleado,
            r.CodigoSucursal, r.Sucursal);
        return Sesion;
    }

    /// <summary>La sesión local se elimina siempre; si el token ya había caducado no es un error.</summary>
    public void CerrarSesion()
    {
        if (Sesion == null)
        {
            return;
        }
        string token = Sesion.Token;
        Sesion = null;
        try
        {
            Enviar(HttpMethod.Post, "/autenticacion/cerrar-sesion", null, token);
        }
        catch (ErrorServicioModelo ex) when (ex.RequiereNuevoLogin)
        {
        }
    }

    // ------------------------------------------------------------------ Cuentas y transacciones

    public CuentaDto ConsultarCuenta(string cuenta) => Get("/cuentas/" + Q(cuenta)).Cuenta ?? throw Inesperada();

    public List<MovimientoDto> ConsultarMovimientos(string cuenta) => Get("/cuentas/" + Q(cuenta) + "/movimientos").Movimientos ?? [];

    /// <summary>RF-08: cuentas del cliente (en cuentas) y totales por moneda (en totales).</summary>
    public RespuestaDto ListarMisCuentas() => Get("/cuentas/mias");

    public RespuestaDto Depositar(string cuenta, decimal importe) => Post("/transacciones/depositos", new { cuenta, importe });

    public RespuestaDto Retirar(string cuenta, decimal importe) => Post("/transacciones/retiros", new { cuenta, importe });

    public RespuestaDto Transferir(string origen, string destino, decimal importe) =>
        Post("/transacciones/transferencias", new { cuentaOrigen = origen, cuentaDestino = destino, importe });

    // ------------------------------------------------------------------ Conversión y agencias (mashup)

    public ConversionDto Convertir(decimal importe, string origen, string destino) =>
        Get($"/conversion?importe={Q(importe)}&origen={Q(origen)}&destino={Q(destino)}").Conversion ?? throw Inesperada();

    public RespuestaDto ConvertirSaldos(string destino) => Get("/conversion/saldos?destino=" + Q(destino));

    public List<AgenciaDto> ListarAgencias() => Get("/agencias").Agencias ?? [];

    public RutaDto CalcularRuta(string agencia, decimal latitud, decimal longitud) =>
        Get($"/agencias/{Q(agencia)}/ruta?lat={Q(latitud)}&lon={Q(longitud)}").Ruta ?? throw Inesperada();

    /// <summary>RF-13: recomendacion, comparacion y advertencia.</summary>
    public RespuestaDto AgenciaMasConveniente(decimal latitud, decimal longitud) =>
        Get($"/agencias/mas-conveniente?lat={Q(latitud)}&lon={Q(longitud)}");

    // ------------------------------------------------------------------ Clientes (administrador)

    public ClienteDto RegistrarCliente(ClienteDto cliente) => Post("/clientes", cliente).Cliente ?? throw Inesperada();

    public List<ClienteDto> ListarClientes(string filtro) => Get("/clientes?filtro=" + Q(filtro)).Clientes ?? [];

    public ClienteDto ConsultarCliente(string codigo) => Get("/clientes/" + Q(codigo)).Cliente ?? throw Inesperada();

    // ------------------------------------------------------------------ Comercios, cobros y pagos QR

    public List<EstablecimientoDto> ListarEstablecimientos() => Get("/comercios").Establecimientos ?? [];

    public EstablecimientoDto RegistrarEstablecimiento(EstablecimientoDto datos) =>
        Post("/comercios", datos).Establecimiento ?? throw Inesperada();

    public EstablecimientoDto CambiarEstadoEstablecimiento(long id, string estado) =>
        Put($"/comercios/{id}/estado", new { estado }).Establecimiento ?? throw Inesperada();

    public CobroDto GenerarCobro(long idEstablecimiento, decimal importe, string? concepto, int minutos) =>
        Post($"/comercios/{idEstablecimiento}/cobros", new { importe, concepto, minutosVigencia = minutos }).Cobro ?? throw Inesperada();

    /// <summary>PNG del cobro (decodificado del base64 que envía el servidor).</summary>
    public byte[] ObtenerImagenCobro(string tokenQR) =>
        Convert.FromBase64String(Get("/cobros/" + Q(tokenQR) + "/imagen").ImagenQR ?? throw Inesperada());

    public CobroDto ConsultarCobro(string contenido) => Post("/cobros/consultar", new { contenido }).Cobro ?? throw Inesperada();

    /// <summary>claveIdempotencia: la misma en los reintentos del mismo pago. No se envía importe.</summary>
    public PagoDto PagarCobro(string tokenQR, string cuentaOrigen, string claveIdempotencia) =>
        Post("/pagos", new { tokenQR, cuentaOrigen, claveIdempotencia }).Pago ?? throw Inesperada();

    public CobroDto CancelarCobro(string tokenQR) => Put("/cobros/" + Q(tokenQR) + "/cancelar", null).Cobro ?? throw Inesperada();

    public PagoDto ConsultarComprobante(string referencia) => Get("/pagos/" + Q(referencia)).Pago ?? throw Inesperada();

    public List<PagoDto> HistorialPagos() => Get("/pagos").Pagos ?? [];

    public ResumenCobrosDto CobrosRecibidos(long? idEstablecimiento) =>
        Get("/cobros" + (idEstablecimiento == null ? "" : "?comercio=" + idEstablecimiento)).Cobros ?? throw Inesperada();

    // ------------------------------------------------------------------ HTTP

    private string Token() => Sesion?.Token ?? throw new ErrorServicioModelo(SesionInvalida, "Debe iniciar sesion.");

    private static ErrorServicioModelo Inesperada() => new(null, "El servidor devolvio una respuesta inesperada.");

    private RespuestaDto Get(string ruta) => Enviar(HttpMethod.Get, ruta, null, Token());

    private RespuestaDto Post(string ruta, object cuerpo) => Enviar(HttpMethod.Post, ruta, cuerpo, Token());

    private RespuestaDto Put(string ruta, object? cuerpo) => Enviar(HttpMethod.Put, ruta, cuerpo, Token());

    /// <summary>Valor de la ruta o de la query, codificado y con punto decimal.</summary>
    private static string Q(object valor) => Uri.EscapeDataString(Convert.ToString(valor, CultureInfo.InvariantCulture) ?? "");

    /// <summary>
    /// Envía la petición y traduce el resultado. Un estado distinto de 2xx trae el JSON de error con su
    /// código; una falla de red o de tiempo no tiene código (no se sabe si llegó al servidor).
    /// </summary>
    private RespuestaDto Enviar(HttpMethod metodo, string ruta, object? cuerpo, string? token)
    {
        using var peticion = new HttpRequestMessage(metodo, baseUrl + ruta);
        peticion.Headers.Accept.Add(new MediaTypeWithQualityHeaderValue("application/json"));
        if (token != null)
        {
            peticion.Headers.Authorization = new AuthenticationHeaderValue("Bearer", token);
        }
        if (cuerpo != null)
        {
            peticion.Content = JsonContent.Create(cuerpo, cuerpo.GetType(), options: Json);
        }
        string texto;
        int estado;
        try
        {
            using HttpResponseMessage respuesta = Http.Send(peticion);
            estado = (int)respuesta.StatusCode;
            texto = respuesta.Content.ReadAsStringAsync().GetAwaiter().GetResult();
        }
        catch (OperationCanceledException)
        {
            throw new ErrorServicioModelo(null, "El servidor " + baseUrl + " tardo demasiado en responder.");
        }
        catch (Exception ex) when (ex is HttpRequestException or IOException)
        {
            throw new ErrorServicioModelo(null, "No se pudo comunicar con el servidor " + baseUrl + ". Verifique que este activo.");
        }

        RespuestaDto? json = Leer(texto);
        if (estado < 200 || estado >= 300)
        {
            if (json?.Codigo == SesionInvalida)
            {
                Sesion = null;
            }
            throw new ErrorServicioModelo(json?.Codigo, json?.Mensaje ?? "Error HTTP " + estado + ".");
        }
        return json?.Estado == EstadoOk ? json : throw Inesperada();
    }

    private static RespuestaDto? Leer(string texto)
    {
        try
        {
            return JsonSerializer.Deserialize<RespuestaDto>(texto, Json);
        }
        catch (JsonException)
        {
            return null;
        }
    }
}
