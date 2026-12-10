using System.Globalization;
using System.Runtime.Serialization;
using System.ServiceModel;
using System.ServiceModel.Channels;
using ec.edu.monster.modelo;

namespace ec.edu.monster.servicio;

/// <summary>
/// Implementación SOAP de IServicioEureka y única clase que conoce el protocolo. Crea los canales
/// (ChannelFactory) de los 7 servicios de WS_EUREKA_NUBE_DOTNET_SOAP con el contrato copiado del WSDL,
/// agrega el token en la cabecera SOAP &lt;token&gt; y convierte cada SOAP Fault en ErrorServicioModelo con
/// su código. Es la misma lógica que ClienteWSEureka de la consola; aquí cada llamada corre fuera del hilo
/// de la interfaz para que la ventana no se congele mientras el servidor consulta RDS, OSRM o Frankfurter.
/// </summary>
public sealed class ServicioEurekaSoap : IServicioEureka, IDisposable
{
    private const string EstadoOk = "OK";
    // OSRM y Frankfurter se consultan en el servidor: una ruta puede tardar varios segundos
    private static readonly TimeSpan TiempoEspera = TimeSpan.FromSeconds(30);

    private readonly string baseUrl;
    private readonly string equipo;
    private readonly ChannelFactory<IAutenticacionWS> autenticacion;
    private readonly ChannelFactory<ICuentaWS> cuentas;
    private readonly ChannelFactory<ITransaccionWS> transacciones;
    private readonly ChannelFactory<IConversionWS> conversion;
    private readonly ChannelFactory<IAgenciaWS> agencias;
    private readonly ChannelFactory<IClienteWS> clientes;
    private readonly ChannelFactory<IPagoQRWS> pagos;

    public ServicioEurekaSoap(OpcionesCliente opciones)
    {
        baseUrl = opciones.UrlServidor.Trim().TrimEnd('/');
        equipo = string.IsNullOrWhiteSpace(opciones.NombreEquipo) ? "ESCRITORIO" : opciones.NombreEquipo;
        autenticacion = Fabrica<IAutenticacionWS>("AutenticacionWS.svc");
        cuentas = Fabrica<ICuentaWS>("CuentaWS.svc");
        transacciones = Fabrica<ITransaccionWS>("TransaccionWS.svc");
        conversion = Fabrica<IConversionWS>("ConversionWS.svc");
        agencias = Fabrica<IAgenciaWS>("AgenciaWS.svc");
        clientes = Fabrica<IClienteWS>("ClienteWS.svc");
        pagos = Fabrica<IPagoQRWS>("PagoQRWS.svc");
    }

    public string UrlServidor => baseUrl;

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
        binding.ReaderQuotas.MaxStringContentLength = 4 * 1024 * 1024;
        return new ChannelFactory<T>(binding, new EndpointAddress(baseUrl + "/" + servicio));
    }

    // ------------------------------------------------------------------ Autenticación (RF-01, RF-02)

    public async Task<SesionModelo> IniciarSesionAsync(TipoUsuario tipo, string usuario, string clave)
    {
        string tipoTexto = tipo == TipoUsuario.Cliente ? "CLIENTE" : "EMPLEADO";
        RespuestaDto r = await Invocar(autenticacion, null, c => c.IniciarSesion(tipoTexto, usuario, clave, equipo));
        if (string.IsNullOrWhiteSpace(r.Token) || string.IsNullOrWhiteSpace(r.Rol)
            || !DateTimeOffset.TryParse(r.ExpiraEn, CultureInfo.InvariantCulture, DateTimeStyles.RoundtripKind, out DateTimeOffset expira))
        {
            throw new ErrorServicioModelo(null, "El servidor devolvió una sesión inválida.");
        }
        return new SesionModelo(r.Token, expira, r.Rol, r.CodigoCliente, r.CodigoEmpleado, r.NombreEmpleado,
            r.CodigoSucursal, r.Sucursal);
    }

    public Task CerrarSesionAsync(string token) => Invocar(autenticacion, token, c => c.CerrarSesion());

    // ------------------------------------------------------------------ Cuentas y transacciones

    public async Task<CuentaDto> ConsultarCuentaAsync(string token, string cuenta) =>
        (await Invocar(cuentas, token, c => c.ConsultarCuenta(cuenta))).Cuenta ?? throw Inesperada();

    public async Task<IReadOnlyList<MovimientoDto>> ConsultarMovimientosAsync(string token, string cuenta) =>
        (await Invocar(cuentas, token, c => c.ConsultarMovimientos(cuenta))).Movimientos ?? [];

    public async Task<MisCuentasModelo> ListarMisCuentasAsync(string token)
    {
        RespuestaDto r = await Invocar(cuentas, token, c => c.ListarMisCuentas());
        return new MisCuentasModelo(r.Cuentas ?? [], r.Totales ?? []);
    }

    public async Task<ResultadoTransaccionModelo> DepositarAsync(string token, string cuenta, decimal importe) =>
        AResultado(await Invocar(transacciones, token, c => c.Depositar(cuenta, importe)));

    public async Task<ResultadoTransaccionModelo> RetirarAsync(string token, string cuenta, decimal importe) =>
        AResultado(await Invocar(transacciones, token, c => c.Retirar(cuenta, importe)));

    public async Task<ResultadoTransaccionModelo> TransferirAsync(string token, string cuentaOrigen, string cuentaDestino, decimal importe) =>
        AResultado(await Invocar(transacciones, token, c => c.Transferir(cuentaOrigen, cuentaDestino, importe)));

    private static ResultadoTransaccionModelo AResultado(RespuestaDto r) =>
        new(r.Mensaje, r.NuevoSaldo, r.NumeroMovimiento, r.NumeroMovimientoDestino);

    // ------------------------------------------------------------------ Conversión y agencias (mashup en el servidor)

    public async Task<ConversionDto> ConvertirAsync(string token, decimal importe, string monedaOrigen, string monedaDestino) =>
        (await Invocar(conversion, token, c => c.Convertir(importe, monedaOrigen, monedaDestino))).Conversion ?? throw Inesperada();

    public async Task<SaldosConvertidosModelo> ConvertirSaldosAsync(string token, string monedaDestino)
    {
        RespuestaDto r = await Invocar(conversion, token, c => c.ConvertirSaldos(monedaDestino));
        return new SaldosConvertidosModelo(monedaDestino, r.SaldosConvertidos ?? [], r.TotalConvertido, r.Advertencia);
    }

    public async Task<IReadOnlyList<AgenciaDto>> ListarAgenciasAsync(string token) =>
        (await Invocar(agencias, token, c => c.ListarAgencias())).Agencias ?? [];

    public async Task<RutaDto> CalcularRutaAsync(string token, string codigoAgencia, decimal latitud, decimal longitud) =>
        (await Invocar(agencias, token, c => c.CalcularRuta(codigoAgencia, latitud, longitud))).Ruta ?? throw Inesperada();

    public async Task<AgenciaConvenienteModelo> AgenciaMasConvenienteAsync(string token, decimal latitud, decimal longitud)
    {
        RespuestaDto r = await Invocar(agencias, token, c => c.AgenciaMasConveniente(latitud, longitud));
        return new AgenciaConvenienteModelo(r.Recomendacion ?? throw Inesperada(), r.Comparacion ?? [], r.Advertencia);
    }

    // ------------------------------------------------------------------ Clientes (administrador)

    public async Task<ClienteDto> RegistrarClienteAsync(string token, ClienteDto cliente) =>
        (await Invocar(clientes, token, c => c.RegistrarCliente(cliente))).Cliente ?? throw Inesperada();

    public async Task<IReadOnlyList<ClienteDto>> ListarClientesAsync(string token, string filtro) =>
        (await Invocar(clientes, token, c => c.ListarClientes(filtro))).Clientes ?? [];

    public async Task<ClienteDto> ConsultarClienteAsync(string token, string codigo) =>
        (await Invocar(clientes, token, c => c.ConsultarCliente(codigo))).Cliente ?? throw Inesperada();

    // ------------------------------------------------------------------ Comercios, cobros y pagos QR

    public async Task<IReadOnlyList<EstablecimientoDto>> ListarEstablecimientosAsync(string token) =>
        (await Invocar(pagos, token, c => c.ListarEstablecimientos())).Establecimientos ?? [];

    public async Task<EstablecimientoDto> RegistrarEstablecimientoAsync(string token, EstablecimientoDto establecimiento) =>
        (await Invocar(pagos, token, c => c.RegistrarEstablecimiento(establecimiento))).Establecimiento ?? throw Inesperada();

    public async Task<EstablecimientoDto> CambiarEstadoEstablecimientoAsync(string token, long id, string estado) =>
        (await Invocar(pagos, token, c => c.CambiarEstadoEstablecimiento(id, estado))).Establecimiento ?? throw Inesperada();

    public async Task<CobroDto> GenerarCobroAsync(string token, long idEstablecimiento, decimal importe, string? concepto, int minutosVigencia) =>
        (await Invocar(pagos, token, c => c.GenerarCobro(idEstablecimiento, importe, concepto ?? "", minutosVigencia))).Cobro
        ?? throw Inesperada();

    public async Task<string> ObtenerImagenCobroAsync(string token, string tokenQR) =>
        (await Invocar(pagos, token, c => c.ObtenerImagenCobro(tokenQR))).ImagenQR ?? throw Inesperada();

    public async Task<CobroDto> ConsultarCobroAsync(string token, string contenido) =>
        (await Invocar(pagos, token, c => c.ConsultarCobro(contenido))).Cobro ?? throw Inesperada();

    public async Task<PagoDto> PagarCobroAsync(string token, string tokenQR, string cuentaOrigen, string claveIdempotencia) =>
        (await Invocar(pagos, token, c => c.PagarCobro(tokenQR, cuentaOrigen, claveIdempotencia))).Pago ?? throw Inesperada();

    public async Task<CobroDto> CancelarCobroAsync(string token, string tokenQR) =>
        (await Invocar(pagos, token, c => c.CancelarCobro(tokenQR))).Cobro ?? throw Inesperada();

    public async Task<PagoDto> ConsultarComprobanteAsync(string token, string referencia) =>
        (await Invocar(pagos, token, c => c.ConsultarComprobante(referencia))).Pago ?? throw Inesperada();

    public async Task<IReadOnlyList<PagoDto>> HistorialPagosAsync(string token) =>
        (await Invocar(pagos, token, c => c.HistorialPagos())).Pagos ?? [];

    public async Task<ResumenCobrosDto> CobrosRecibidosAsync(string token, long? idEstablecimiento) =>
        (await Invocar(pagos, token, c => c.CobrosRecibidos(idEstablecimiento))).Cobros ?? throw Inesperada();

    // ------------------------------------------------------------------ Soporte

    private static ErrorServicioModelo Inesperada() => new(null, "El servidor devolvió una respuesta inesperada.");

    private Task<RespuestaDto> Invocar<T>(ChannelFactory<T> fabrica, string? token, Func<T, RespuestaDto> llamada) where T : class
    {
        return Task.Run(() => InvocarSincrono(fabrica, token, llamada));
    }

    // OperationContextScope debe abrirse y cerrarse en el mismo hilo: por eso la llamada es síncrona dentro de Task.Run
    private RespuestaDto InvocarSincrono<T>(ChannelFactory<T> fabrica, string? token, Func<T, RespuestaDto> llamada) where T : class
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
            throw LeerFault(ex);
        }
        catch (TimeoutException)
        {
            throw new ErrorServicioModelo(null, "El servidor " + baseUrl + " tardó demasiado en responder.", true);
        }
        catch (Exception ex) when (ex is CommunicationException || ex is SerializationException)
        {
            throw new ErrorServicioModelo(null,
                "No se pudo comunicar con el servidor " + baseUrl + ". Verifica que WS_EUREKA_NUBE_DOTNET_SOAP esté iniciado.", true);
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

    public void Dispose()
    {
        foreach (ICommunicationObject fabrica in new ICommunicationObject[] { autenticacion, cuentas, transacciones, conversion, agencias, clientes, pagos })
        {
            fabrica.Abort();
        }
    }
}
