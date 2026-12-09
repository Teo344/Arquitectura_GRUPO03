using System.Globalization;
using System.Runtime.Serialization;
using System.ServiceModel;
using System.ServiceModel.Channels;
using ec.edu.monster.modelo;
using Microsoft.Extensions.Configuration;

namespace ec.edu.monster.servicio;

/// <summary>
/// Única capa que conoce SOAP: crea los canales (ChannelFactory) de los 7 servicios de
/// WS_EUREKA_NUBE_DOTNET_SOAP, agrega el token en la cabecera &lt;token&gt;, convierte las respuestas en
/// datos del modelo y cada SOAP Fault en ErrorServicioModelo con su código (AUTH-005, QR-004…).
/// </summary>
public class ClienteWSEureka
{
    private const string EstadoOk = "OK";
    private const string SesionInvalida = "AUTH-003";
    // OSRM y Frankfurter se consultan en el servidor: una ruta puede tardar varios segundos
    private static readonly TimeSpan TiempoEspera = TimeSpan.FromSeconds(30);

    private readonly string baseUrl;
    private readonly ChannelFactory<IAutenticacionWS> autenticacion;
    private readonly ChannelFactory<ICuentaWS> cuentas;
    private readonly ChannelFactory<ITransaccionWS> transacciones;
    private readonly ChannelFactory<IConversionWS> conversion;
    private readonly ChannelFactory<IAgenciaWS> agencias;
    private readonly ChannelFactory<IClienteWS> clientes;
    private readonly ChannelFactory<IPagoQRWS> pagos;

    public SesionModelo? Sesion { get; private set; }

    public string EndpointActivo => baseUrl;

    public ClienteWSEureka(string? url = null)
    {
        baseUrl = url?.TrimEnd('/') ?? UrlConfigurada();
        autenticacion = Fabrica<IAutenticacionWS>("AutenticacionWS.svc");
        cuentas = Fabrica<ICuentaWS>("CuentaWS.svc");
        transacciones = Fabrica<ITransaccionWS>("TransaccionWS.svc");
        conversion = Fabrica<IConversionWS>("ConversionWS.svc");
        agencias = Fabrica<IAgenciaWS>("AgenciaWS.svc");
        clientes = Fabrica<IClienteWS>("ClienteWS.svc");
        pagos = Fabrica<IPagoQRWS>("PagoQRWS.svc");
    }

    /// <summary>Servidor:Url de appsettings.json (RNF-010); -url en la línea de comandos tiene prioridad.</summary>
    private static string UrlConfigurada()
    {
        IConfiguration configuracion = new ConfigurationBuilder()
            .SetBasePath(AppContext.BaseDirectory)
            .AddJsonFile("appsettings.json", optional: true)
            .AddEnvironmentVariablesCompat()
            .Build();
        string? url = configuracion["Servidor:Url"];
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
        return normalizada;
    }

    // Las fábricas se crean una vez y se reutilizan; cada operación usa un canal propio
    private ChannelFactory<T> Fabrica<T>(string servicio)
    {
        var binding = new BasicHttpBinding(baseUrl.StartsWith("https:", StringComparison.OrdinalIgnoreCase)
            ? BasicHttpSecurityMode.Transport : BasicHttpSecurityMode.None)
        {
            MaxReceivedMessageSize = 4 * 1024 * 1024,
            OpenTimeout = TiempoEspera,
            CloseTimeout = TiempoEspera,
            SendTimeout = TiempoEspera,
            ReceiveTimeout = TiempoEspera
        };
        return new ChannelFactory<T>(binding, new EndpointAddress(baseUrl + "/" + servicio));
    }

    // ------------------------------------------------------------------ Autenticación (RF-01, RF-02)

    public SesionModelo IniciarSesion(TipoUsuario tipo, string usuario, string clave)
    {
        Sesion = null;
        string tipoTexto = tipo == TipoUsuario.Cliente ? "CLIENTE" : "EMPLEADO";
        RespuestaDto r = Invocar(autenticacion, null, c => c.IniciarSesion(tipoTexto, usuario, clave, Environment.MachineName));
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
            Invocar(autenticacion, token, c => c.CerrarSesion());
        }
        catch (ErrorServicioModelo ex) when (ex.RequiereNuevoLogin)
        {
        }
    }

    // ------------------------------------------------------------------ Cuentas y transacciones

    public CuentaDto ConsultarCuenta(string cuenta) =>
        Invocar(cuentas, Token(), c => c.ConsultarCuenta(cuenta)).Cuenta ?? throw Inesperada();

    public List<MovimientoDto> ConsultarMovimientos(string cuenta) =>
        Invocar(cuentas, Token(), c => c.ConsultarMovimientos(cuenta)).Movimientos ?? [];

    /// <summary>RF-08: cuentas del cliente (en cuentas) y totales por moneda (en totales).</summary>
    public RespuestaDto ListarMisCuentas() => Invocar(cuentas, Token(), c => c.ListarMisCuentas());

    public RespuestaDto Depositar(string cuenta, decimal importe) =>
        Invocar(transacciones, Token(), c => c.Depositar(cuenta, importe));

    public RespuestaDto Retirar(string cuenta, decimal importe) =>
        Invocar(transacciones, Token(), c => c.Retirar(cuenta, importe));

    public RespuestaDto Transferir(string origen, string destino, decimal importe) =>
        Invocar(transacciones, Token(), c => c.Transferir(origen, destino, importe));

    // ------------------------------------------------------------------ Conversión y agencias (mashup)

    public ConversionDto Convertir(decimal importe, string origen, string destino) =>
        Invocar(conversion, Token(), c => c.Convertir(importe, origen, destino)).Conversion ?? throw Inesperada();

    public RespuestaDto ConvertirSaldos(string destino) => Invocar(conversion, Token(), c => c.ConvertirSaldos(destino));

    public List<AgenciaDto> ListarAgencias() => Invocar(agencias, Token(), c => c.ListarAgencias()).Agencias ?? [];

    public RutaDto CalcularRuta(string agencia, decimal latitud, decimal longitud) =>
        Invocar(agencias, Token(), c => c.CalcularRuta(agencia, latitud, longitud)).Ruta ?? throw Inesperada();

    /// <summary>RF-13: recomendacion, comparacion y advertencia.</summary>
    public RespuestaDto AgenciaMasConveniente(decimal latitud, decimal longitud) =>
        Invocar(agencias, Token(), c => c.AgenciaMasConveniente(latitud, longitud));

    // ------------------------------------------------------------------ Clientes (administrador)

    public ClienteDto RegistrarCliente(ClienteDto cliente) =>
        Invocar(clientes, Token(), c => c.RegistrarCliente(cliente)).Cliente ?? throw Inesperada();

    public List<ClienteDto> ListarClientes(string filtro) => Invocar(clientes, Token(), c => c.ListarClientes(filtro)).Clientes ?? [];

    public ClienteDto ConsultarCliente(string codigo) =>
        Invocar(clientes, Token(), c => c.ConsultarCliente(codigo)).Cliente ?? throw Inesperada();

    // ------------------------------------------------------------------ Comercios, cobros y pagos QR

    public List<EstablecimientoDto> ListarEstablecimientos() =>
        Invocar(pagos, Token(), c => c.ListarEstablecimientos()).Establecimientos ?? [];

    public EstablecimientoDto RegistrarEstablecimiento(EstablecimientoDto datos) =>
        Invocar(pagos, Token(), c => c.RegistrarEstablecimiento(datos)).Establecimiento ?? throw Inesperada();

    public EstablecimientoDto CambiarEstadoEstablecimiento(long id, string estado) =>
        Invocar(pagos, Token(), c => c.CambiarEstadoEstablecimiento(id, estado)).Establecimiento ?? throw Inesperada();

    public CobroDto GenerarCobro(long idEstablecimiento, decimal importe, string? concepto, int minutos) =>
        Invocar(pagos, Token(), c => c.GenerarCobro(idEstablecimiento, importe, concepto ?? "", minutos)).Cobro ?? throw Inesperada();

    /// <summary>PNG del cobro (decodificado del base64 que envía el servidor).</summary>
    public byte[] ObtenerImagenCobro(string tokenQR) =>
        Convert.FromBase64String(Invocar(pagos, Token(), c => c.ObtenerImagenCobro(tokenQR)).ImagenQR ?? throw Inesperada());

    public CobroDto ConsultarCobro(string contenido) =>
        Invocar(pagos, Token(), c => c.ConsultarCobro(contenido)).Cobro ?? throw Inesperada();

    /// <summary>claveIdempotencia: la misma en los reintentos del mismo pago. No se envía importe.</summary>
    public PagoDto PagarCobro(string tokenQR, string cuentaOrigen, string claveIdempotencia) =>
        Invocar(pagos, Token(), c => c.PagarCobro(tokenQR, cuentaOrigen, claveIdempotencia)).Pago ?? throw Inesperada();

    public CobroDto CancelarCobro(string tokenQR) => Invocar(pagos, Token(), c => c.CancelarCobro(tokenQR)).Cobro ?? throw Inesperada();

    public PagoDto ConsultarComprobante(string referencia) =>
        Invocar(pagos, Token(), c => c.ConsultarComprobante(referencia)).Pago ?? throw Inesperada();

    public List<PagoDto> HistorialPagos() => Invocar(pagos, Token(), c => c.HistorialPagos()).Pagos ?? [];

    public ResumenCobrosDto CobrosRecibidos(long? idEstablecimiento) =>
        Invocar(pagos, Token(), c => c.CobrosRecibidos(idEstablecimiento)).Cobros ?? throw Inesperada();

    // ------------------------------------------------------------------ Soporte

    private string Token() => Sesion?.Token ?? throw new ErrorServicioModelo(SesionInvalida, "Debe iniciar sesion.");

    private static ErrorServicioModelo Inesperada() => new(null, "El servidor devolvio una respuesta inesperada.");

    private RespuestaDto Invocar<T>(ChannelFactory<T> fabrica, string? token, Func<T, RespuestaDto> llamada) where T : class
    {
        T? canal = null;
        bool completado = false;
        RespuestaDto respuesta;
        try
        {
            canal = fabrica.CreateChannel();
            using (new OperationContextScope((IContextChannel)canal))
            {
                if (token != null)
                {
                    OperationContext.Current.OutgoingMessageHeaders.Add(MessageHeader.CreateHeader("token", Contrato.Namespace, token));
                }
                respuesta = llamada(canal);
            }
            completado = true;
        }
        catch (FaultException ex)
        {
            ErrorServicioModelo error = LeerFault(ex);
            if (error.RequiereNuevoLogin)
            {
                Sesion = null;
            }
            throw error;
        }
        catch (TimeoutException)
        {
            throw new ErrorServicioModelo(null, "El servidor " + baseUrl + " tardo demasiado en responder.");
        }
        catch (Exception ex) when (ex is CommunicationException || ex is SerializationException)
        {
            throw new ErrorServicioModelo(null, "No se pudo comunicar con el servidor " + baseUrl + ". Verifique que este activo.");
        }
        finally
        {
            Cerrar(canal as ICommunicationObject, completado);
        }
        if (respuesta == null || respuesta.Estado != EstadoOk)
        {
            throw Inesperada();
        }
        return respuesta;
    }

    // El inspector del token del servidor envía el Fault sin la acción del FaultContract
    private static ErrorServicioModelo LeerFault(FaultException ex)
    {
        ErrorServicio? detalle = (ex as FaultException<ErrorServicio>)?.Detail;
        if (detalle == null)
        {
            MessageFault fallo = ex.CreateMessageFault();
            if (fallo.HasDetail)
            {
                try
                {
                    detalle = fallo.GetDetail<ErrorServicio>();
                }
                catch (SerializationException)
                {
                }
            }
        }
        string mensaje = ex.Reason.ToString();
        return detalle == null ? new ErrorServicioModelo(null, mensaje) : new ErrorServicioModelo(detalle.Codigo, detalle.Mensaje ?? mensaje);
    }

    private static void Cerrar(ICommunicationObject? recurso, bool completado)
    {
        if (recurso == null)
        {
            return;
        }
        if (!completado || recurso.State == CommunicationState.Faulted)
        {
            recurso.Abort();
            return;
        }
        try
        {
            recurso.Close();
        }
        catch (Exception e) when (e is CommunicationException or TimeoutException)
        {
            recurso.Abort();
        }
    }
}

internal static class ConfiguracionExtensiones
{
    /// <summary>Eureka_Servidor__Url en el entorno sobrescribe appsettings.json.</summary>
    public static IConfigurationBuilder AddEnvironmentVariablesCompat(this IConfigurationBuilder builder)
    {
        string? url = Environment.GetEnvironmentVariable("Eureka_Servidor__Url");
        return url == null ? builder : builder.AddInMemoryCollection([new KeyValuePair<string, string?>("Servidor:Url", url)]);
    }
}
