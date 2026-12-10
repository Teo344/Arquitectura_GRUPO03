using System.Globalization;
using System.Net.Http.Headers;
using System.Net.Http.Json;
using System.Text.Json;
using System.Text.Json.Serialization;
using ec.edu.monster.modelo;

namespace ec.edu.monster.servicio;

/// <summary>
/// Implementación REST de IServicioEureka y única clase que conoce HTTP y JSON. Llama a las rutas de
/// WS_EUREKA_NUBE_DOTNET_REST (/api), envía el token en Authorization: Bearer y convierte cada error JSON
/// {estado, codigo, mensaje} en ErrorServicioModelo con su código. Es la misma lógica que ClienteRESTEureka
/// de la consola; aquí las llamadas son asíncronas para que la ventana no se congele mientras el servidor
/// consulta RDS, OSRM o Frankfurter.
/// </summary>
public sealed class ServicioEurekaRest : IServicioEureka, IDisposable
{
    private const string EstadoOk = "OK";
    private const string RaizApi = "/api";

    // camelCase al enviar y sin distinguir mayúsculas al leer, como el JSON del servidor
    private static readonly JsonSerializerOptions Json = new(JsonSerializerDefaults.Web)
    {
        DefaultIgnoreCondition = JsonIgnoreCondition.WhenWritingNull
    };

    private readonly string baseUrl;
    private readonly string equipo;
    private readonly HttpClient http;

    public ServicioEurekaRest(OpcionesCliente opciones)
    {
        // La URL se acepta con o sin /api al final
        string url = opciones.UrlServidor.Trim().TrimEnd('/');
        baseUrl = url.EndsWith(RaizApi, StringComparison.OrdinalIgnoreCase) ? url : url + RaizApi;
        equipo = string.IsNullOrWhiteSpace(opciones.NombreEquipo) ? "ESCRITORIO" : opciones.NombreEquipo;

        // Un solo HttpClient reutiliza las conexiones; no sigue redirecciones para no enviar el token a otro host.
        // OSRM y Frankfurter se consultan en el servidor: una ruta puede tardar varios segundos.
        http = new HttpClient(new SocketsHttpHandler
        {
            ConnectTimeout = TimeSpan.FromSeconds(8),
            PooledConnectionLifetime = TimeSpan.FromMinutes(2),
            AllowAutoRedirect = false
        })
        {
            Timeout = TimeSpan.FromSeconds(30)
        };
    }

    public string UrlServidor => baseUrl;

    // ------------------------------------------------------------------ Autenticación (RF-01, RF-02)

    public async Task<SesionModelo> IniciarSesionAsync(TipoUsuario tipo, string usuario, string clave)
    {
        RespuestaDto r = await Post("/autenticacion/login", null, new
        {
            tipo = tipo == TipoUsuario.Cliente ? "CLIENTE" : "EMPLEADO", usuario, clave, equipo
        });
        if (string.IsNullOrWhiteSpace(r.Token) || string.IsNullOrWhiteSpace(r.Rol)
            || !DateTimeOffset.TryParse(r.ExpiraEn, CultureInfo.InvariantCulture, DateTimeStyles.RoundtripKind, out DateTimeOffset expira))
        {
            throw new ErrorServicioModelo(null, "El servidor devolvió una sesión inválida.");
        }
        return new SesionModelo(r.Token, expira, r.Rol, r.CodigoCliente, r.CodigoEmpleado, r.NombreEmpleado,
            r.CodigoSucursal, r.Sucursal);
    }

    public Task CerrarSesionAsync(string token) => Post("/autenticacion/cerrar-sesion", token, null);

    // ------------------------------------------------------------------ Cuentas y transacciones

    public async Task<CuentaDto> ConsultarCuentaAsync(string token, string cuenta) =>
        (await Get($"/cuentas/{Q(cuenta)}", token)).Cuenta ?? throw Inesperada();

    public async Task<IReadOnlyList<MovimientoDto>> ConsultarMovimientosAsync(string token, string cuenta) =>
        (await Get($"/cuentas/{Q(cuenta)}/movimientos", token)).Movimientos ?? [];

    public async Task<MisCuentasModelo> ListarMisCuentasAsync(string token)
    {
        RespuestaDto r = await Get("/cuentas/mias", token);
        return new MisCuentasModelo(r.Cuentas ?? [], r.Totales ?? []);
    }

    public async Task<ResultadoTransaccionModelo> DepositarAsync(string token, string cuenta, decimal importe) =>
        AResultado(await Post("/transacciones/depositos", token, new { cuenta, importe }));

    public async Task<ResultadoTransaccionModelo> RetirarAsync(string token, string cuenta, decimal importe) =>
        AResultado(await Post("/transacciones/retiros", token, new { cuenta, importe }));

    public async Task<ResultadoTransaccionModelo> TransferirAsync(string token, string cuentaOrigen, string cuentaDestino, decimal importe) =>
        AResultado(await Post("/transacciones/transferencias", token, new { cuentaOrigen, cuentaDestino, importe }));

    private static ResultadoTransaccionModelo AResultado(RespuestaDto r) =>
        new(r.Mensaje, r.NuevoSaldo, r.NumeroMovimiento, r.NumeroMovimientoDestino);

    // ------------------------------------------------------------------ Conversión y agencias (mashup en el servidor)

    public async Task<ConversionDto> ConvertirAsync(string token, decimal importe, string monedaOrigen, string monedaDestino) =>
        (await Get($"/conversion?importe={Q(importe)}&origen={Q(monedaOrigen)}&destino={Q(monedaDestino)}", token)).Conversion
        ?? throw Inesperada();

    public async Task<SaldosConvertidosModelo> ConvertirSaldosAsync(string token, string monedaDestino)
    {
        RespuestaDto r = await Get($"/conversion/saldos?destino={Q(monedaDestino)}", token);
        return new SaldosConvertidosModelo(monedaDestino, r.SaldosConvertidos ?? [], r.TotalConvertido, r.Advertencia);
    }

    public async Task<IReadOnlyList<AgenciaDto>> ListarAgenciasAsync(string token) =>
        (await Get("/agencias", token)).Agencias ?? [];

    public async Task<RutaDto> CalcularRutaAsync(string token, string codigoAgencia, decimal latitud, decimal longitud) =>
        (await Get($"/agencias/{Q(codigoAgencia)}/ruta?lat={Q(latitud)}&lon={Q(longitud)}", token)).Ruta ?? throw Inesperada();

    public async Task<AgenciaConvenienteModelo> AgenciaMasConvenienteAsync(string token, decimal latitud, decimal longitud)
    {
        RespuestaDto r = await Get($"/agencias/mas-conveniente?lat={Q(latitud)}&lon={Q(longitud)}", token);
        return new AgenciaConvenienteModelo(r.Recomendacion ?? throw Inesperada(), r.Comparacion ?? [], r.Advertencia);
    }

    // ------------------------------------------------------------------ Clientes (administrador)

    public async Task<ClienteDto> RegistrarClienteAsync(string token, ClienteDto cliente) =>
        (await Post("/clientes", token, cliente)).Cliente ?? throw Inesperada();

    public async Task<IReadOnlyList<ClienteDto>> ListarClientesAsync(string token, string filtro) =>
        (await Get($"/clientes?filtro={Q(filtro)}", token)).Clientes ?? [];

    public async Task<ClienteDto> ConsultarClienteAsync(string token, string codigo) =>
        (await Get($"/clientes/{Q(codigo)}", token)).Cliente ?? throw Inesperada();

    // ------------------------------------------------------------------ Comercios, cobros y pagos QR

    public async Task<IReadOnlyList<EstablecimientoDto>> ListarEstablecimientosAsync(string token) =>
        (await Get("/comercios", token)).Establecimientos ?? [];

    public async Task<EstablecimientoDto> RegistrarEstablecimientoAsync(string token, EstablecimientoDto establecimiento) =>
        (await Post("/comercios", token, establecimiento)).Establecimiento ?? throw Inesperada();

    public async Task<EstablecimientoDto> CambiarEstadoEstablecimientoAsync(string token, long id, string estado) =>
        (await Put($"/comercios/{Q(id)}/estado", token, new { estado })).Establecimiento ?? throw Inesperada();

    public async Task<CobroDto> GenerarCobroAsync(string token, long idEstablecimiento, decimal importe, string? concepto, int minutosVigencia) =>
        (await Post($"/comercios/{Q(idEstablecimiento)}/cobros", token, new { importe, concepto, minutosVigencia })).Cobro
        ?? throw Inesperada();

    public async Task<string> ObtenerImagenCobroAsync(string token, string tokenQR) =>
        (await Get($"/cobros/{Q(tokenQR)}/imagen", token)).ImagenQR ?? throw Inesperada();

    public async Task<CobroDto> ConsultarCobroAsync(string token, string contenido) =>
        (await Post("/cobros/consultar", token, new { contenido })).Cobro ?? throw Inesperada();

    public async Task<PagoDto> PagarCobroAsync(string token, string tokenQR, string cuentaOrigen, string claveIdempotencia) =>
        (await Post("/pagos", token, new { tokenQR, cuentaOrigen, claveIdempotencia })).Pago ?? throw Inesperada();

    public async Task<CobroDto> CancelarCobroAsync(string token, string tokenQR) =>
        (await Put($"/cobros/{Q(tokenQR)}/cancelar", token, null)).Cobro ?? throw Inesperada();

    public async Task<PagoDto> ConsultarComprobanteAsync(string token, string referencia) =>
        (await Get($"/pagos/{Q(referencia)}", token)).Pago ?? throw Inesperada();

    public async Task<IReadOnlyList<PagoDto>> HistorialPagosAsync(string token) =>
        (await Get("/pagos", token)).Pagos ?? [];

    public async Task<ResumenCobrosDto> CobrosRecibidosAsync(string token, long? idEstablecimiento) =>
        (await Get("/cobros" + (idEstablecimiento == null ? "" : $"?comercio={Q(idEstablecimiento)}"), token)).Cobros
        ?? throw Inesperada();

    // ------------------------------------------------------------------ HTTP

    private static ErrorServicioModelo Inesperada() => new(null, "El servidor devolvió una respuesta inesperada.");

    private Task<RespuestaDto> Get(string ruta, string token) => Enviar(HttpMethod.Get, ruta, token, null);

    private Task<RespuestaDto> Post(string ruta, string? token, object? cuerpo) => Enviar(HttpMethod.Post, ruta, token, cuerpo);

    private Task<RespuestaDto> Put(string ruta, string token, object? cuerpo) => Enviar(HttpMethod.Put, ruta, token, cuerpo);

    /// <summary>Valor de la ruta o de la query, codificado y con punto decimal.</summary>
    private static string Q(object valor) => Uri.EscapeDataString(Convert.ToString(valor, CultureInfo.InvariantCulture) ?? "");

    /// <summary>
    /// Envía la petición y traduce el resultado. Un estado distinto de 2xx trae el JSON de error con su
    /// código; una falla de red o de tiempo no tiene código (no se sabe si llegó al servidor).
    /// </summary>
    private async Task<RespuestaDto> Enviar(HttpMethod metodo, string ruta, string? token, object? cuerpo)
    {
        string texto;
        int estado;
        try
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
            using HttpResponseMessage respuesta = await http.SendAsync(peticion);
            estado = (int)respuesta.StatusCode;
            texto = await respuesta.Content.ReadAsStringAsync();
        }
        catch (OperationCanceledException)
        {
            throw new ErrorServicioModelo(null, "El servidor " + baseUrl + " tardó demasiado en responder.", true);
        }
        catch (Exception ex) when (ex is HttpRequestException or IOException)
        {
            throw new ErrorServicioModelo(null,
                "No se pudo comunicar con el servidor " + baseUrl + ". Verifica que WS_EUREKA_NUBE_DOTNET_REST esté iniciado.", true);
        }
        catch (Exception ex) when (ex is UriFormatException or InvalidOperationException or NotSupportedException)
        {
            throw new ErrorServicioModelo(null, "La URL del servidor (Servidor:Url en appsettings.json) no es válida: " + baseUrl, true);
        }

        RespuestaDto? json = Leer(texto);
        if (estado is < 200 or >= 300)
        {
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

    public void Dispose() => http.Dispose();
}
