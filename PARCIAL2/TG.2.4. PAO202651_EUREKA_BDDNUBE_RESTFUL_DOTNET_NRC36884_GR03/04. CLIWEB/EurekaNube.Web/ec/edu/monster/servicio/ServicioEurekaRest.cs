using System;
using System.Collections.Generic;
using System.Globalization;
using System.IO;
using System.Net.Http;
using System.Net.Http.Headers;
using System.Net.Http.Json;
using System.Text.Json;
using System.Text.Json.Serialization;
using System.Threading.Tasks;
using ec.edu.monster.modelo;

namespace ec.edu.monster.servicio
{
    /// <summary>
    /// Implementación REST de IServicioEureka y única clase de la web que conoce HTTP y JSON. Llama a las
    /// rutas de WS_EUREKA_NUBE_DOTNET_REST (/api) con el verbo de cada recurso (GET consulta, POST crea,
    /// PUT cambia el estado), envía el token en Authorization: Bearer y convierte cada error JSON
    /// {estado, codigo, mensaje} en ErrorServicioModelo con su código. Es la misma lógica que
    /// ServicioEurekaRest del escritorio; aquí el JSON se lee directamente en los modelos de la web.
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
            equipo = string.IsNullOrWhiteSpace(opciones.NombreEquipo) ? opciones.NombreCliente : opciones.NombreEquipo;

            // Un solo HttpClient para toda la web (servicio singleton): reutiliza las conexiones y no sigue
            // redirecciones para no enviar el token a otro host. OSRM y Frankfurter se consultan en el
            // servidor: una ruta puede tardar varios segundos.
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

        public string UrlServidor
        {
            get { return baseUrl; }
        }

        // ------------------------------------------------------------------ Autenticación (RF-01, RF-02)

        /// <summary>POST /autenticacion/login: el tipo sale del selector; el equipo se guarda en logsession.</summary>
        public async Task<SesionModelo> IniciarSesionAsync(TipoUsuario tipo, string usuario, string clave)
        {
            RespuestaJson r = await Post("/autenticacion/login", null, new { tipo = tipo.ValorServidor(), usuario, clave, equipo });
            if (string.IsNullOrWhiteSpace(r.Token) || string.IsNullOrWhiteSpace(r.Rol))
            {
                throw new ErrorServicioModelo(null, "El servidor no devolvió el token de sesión.");
            }
            return new SesionModelo(r.Token, r.ExpiraEn, r.Rol, r.CodigoCliente, r.CodigoEmpleado, r.NombreEmpleado,
                r.CodigoSucursal, r.Sucursal);
        }

        /// <summary>POST /autenticacion/cerrar-sesion: invalida el token y registra la salida en logsession.</summary>
        public Task CerrarSesionAsync(string token)
        {
            return Post("/autenticacion/cerrar-sesion", token, null);
        }

        // ------------------------------------------------------------------ Cuentas (RF-03, RF-04, RF-08)

        public async Task<CuentaModelo> ConsultarCuentaAsync(string token, string cuenta)
        {
            return (await Get($"/cuentas/{Q(cuenta)}", token)).Cuenta ?? throw Inesperada();
        }

        public async Task<IReadOnlyList<MovimientoModelo>> ConsultarMovimientosAsync(string token, string cuenta)
        {
            return (await Get($"/cuentas/{Q(cuenta)}/movimientos", token)).Movimientos ?? new List<MovimientoModelo>();
        }

        public async Task<MisCuentasModelo> ListarMisCuentasAsync(string token)
        {
            RespuestaJson r = await Get("/cuentas/mias", token);
            return new MisCuentasModelo
            {
                Cuentas = r.Cuentas ?? new List<CuentaModelo>(),
                Totales = r.Totales ?? new List<TotalMonedaModelo>()
            };
        }

        // ------------------------------------------------------------------ Transacciones (RF-05 a RF-07)

        public async Task<ResultadoTransaccionModelo> DepositarAsync(string token, string cuenta, decimal importe)
        {
            return AResultado(await Post("/transacciones/depositos", token, new { cuenta, importe }));
        }

        public async Task<ResultadoTransaccionModelo> RetirarAsync(string token, string cuenta, decimal importe)
        {
            return AResultado(await Post("/transacciones/retiros", token, new { cuenta, importe }));
        }

        public async Task<ResultadoTransaccionModelo> TransferirAsync(string token, string cuentaOrigen, string cuentaDestino,
            decimal importe)
        {
            return AResultado(await Post("/transacciones/transferencias", token, new { cuentaOrigen, cuentaDestino, importe }));
        }

        private static ResultadoTransaccionModelo AResultado(RespuestaJson r)
        {
            return new ResultadoTransaccionModelo(r.Mensaje, r.NuevoSaldo, r.NumeroMovimiento, r.NumeroMovimientoDestino);
        }

        // ------------------------------------------------------------------ Conversión (RF-09, RF-10)

        public async Task<ConversionModelo> ConvertirAsync(string token, decimal importe, string monedaOrigen, string monedaDestino)
        {
            RespuestaJson r = await Get($"/conversion?importe={Q(importe)}&origen={Q(monedaOrigen)}&destino={Q(monedaDestino)}", token);
            return r.Conversion ?? throw Inesperada();
        }

        public async Task<SaldosConvertidosModelo> ConvertirSaldosAsync(string token, string monedaDestino)
        {
            RespuestaJson r = await Get($"/conversion/saldos?destino={Q(monedaDestino)}", token);
            return new SaldosConvertidosModelo
            {
                MonedaDestino = monedaDestino,
                Saldos = r.SaldosConvertidos ?? new List<SaldoConvertidoModelo>(),
                Total = r.TotalConvertido,
                Advertencia = r.Advertencia
            };
        }

        // ------------------------------------------------------------------ Agencias (RF-11 a RF-13)

        public async Task<IReadOnlyList<AgenciaModelo>> ListarAgenciasAsync(string token)
        {
            return (await Get("/agencias", token)).Agencias ?? new List<AgenciaModelo>();
        }

        public async Task<RutaModelo> CalcularRutaAsync(string token, string codigoAgencia, decimal latitud, decimal longitud)
        {
            return (await Get($"/agencias/{Q(codigoAgencia)}/ruta?lat={Q(latitud)}&lon={Q(longitud)}", token)).Ruta
                ?? throw Inesperada();
        }

        /// <summary>La recomendación viene en "recomendacion"; la comparación y la advertencia, en la raíz del JSON.</summary>
        public async Task<RecomendacionModelo> AgenciaMasConvenienteAsync(string token, decimal latitud, decimal longitud)
        {
            RespuestaJson r = await Get($"/agencias/mas-conveniente?lat={Q(latitud)}&lon={Q(longitud)}", token);
            RecomendacionModelo recomendacion = r.Recomendacion ?? throw Inesperada();
            return new RecomendacionModelo
            {
                Agencia = recomendacion.Agencia,
                DistanciaMetros = recomendacion.DistanciaMetros,
                DuracionSegundos = recomendacion.DuracionSegundos,
                Metodo = recomendacion.Metodo,
                Comparacion = r.Comparacion ?? new List<AgenciaDistanciaModelo>(),
                Advertencia = r.Advertencia
            };
        }

        // ------------------------------------------------------------------ Clientes (RF-14, RF-15)

        /// <summary>POST /clientes con el usuario y la clave de banca en línea (BCrypt en el servidor).</summary>
        public async Task<ClienteModelo> RegistrarClienteAsync(string token, ClienteModelo cliente)
        {
            var cuerpo = new
            {
                cedula = cliente.Cedula ?? "",
                nombres = cliente.Nombres ?? "",
                apellidoPaterno = cliente.ApellidoPaterno ?? "",
                apellidoMaterno = cliente.ApellidoMaterno ?? "",
                ciudad = cliente.Ciudad ?? "",
                direccion = cliente.Direccion ?? "",
                telefono = Opcional(cliente.Telefono),
                correo = Opcional(cliente.Correo),
                usuario = Opcional(cliente.Usuario),
                clave = Opcional(cliente.Clave)
            };
            return (await Post("/clientes", token, cuerpo)).Cliente ?? throw Inesperada();
        }

        /// <summary>GET /clientes?filtro= (parte de la cédula, del nombre o del apellido; vacío lista todos).</summary>
        public async Task<IReadOnlyList<ClienteModelo>> ListarClientesAsync(string token, string? filtro)
        {
            return (await Get($"/clientes?filtro={Q(filtro ?? "")}", token)).Clientes ?? new List<ClienteModelo>();
        }

        public async Task<ClienteModelo> ConsultarClienteAsync(string token, string codigo)
        {
            return (await Get($"/clientes/{Q(codigo)}", token)).Cliente ?? throw Inesperada();
        }

        // ------------------------------------------------------------------ Comercios, cobros y pagos QR (RF-16 a RF-23)

        public async Task<IReadOnlyList<EstablecimientoModelo>> ListarEstablecimientosAsync(string token)
        {
            return (await Get("/comercios", token)).Establecimientos ?? new List<EstablecimientoModelo>();
        }

        public async Task<EstablecimientoModelo> RegistrarEstablecimientoAsync(string token, EstablecimientoModelo establecimiento)
        {
            var cuerpo = new
            {
                nombre = establecimiento.Nombre ?? "",
                ruc = establecimiento.Ruc ?? "",
                direccion = Opcional(establecimiento.Direccion),
                telefono = Opcional(establecimiento.Telefono),
                correo = Opcional(establecimiento.Correo),
                codigoClienteDueno = establecimiento.CodigoClienteDueno ?? "",
                cuentaReceptora = establecimiento.CuentaReceptora ?? ""
            };
            return (await Post("/comercios", token, cuerpo)).Establecimiento ?? throw Inesperada();
        }

        /// <summary>PUT /comercios/{id}/estado con {estado: ACTIVO o INACTIVO}.</summary>
        public async Task<EstablecimientoModelo> CambiarEstadoEstablecimientoAsync(string token, long id, string estado)
        {
            return (await Put($"/comercios/{Q(id)}/estado", token, new { estado })).Establecimiento ?? throw Inesperada();
        }

        /// <summary>POST /comercios/{id}/cobros. minutosVigencia de 1 a 60; la moneda es la de la cuenta receptora.</summary>
        public async Task<CobroModelo> GenerarCobroAsync(string token, long idEstablecimiento, decimal importe, string? concepto,
            int minutosVigencia)
        {
            return (await Post($"/comercios/{Q(idEstablecimiento)}/cobros", token, new { importe, concepto, minutosVigencia })).Cobro
                ?? throw Inesperada();
        }

        public async Task<string> ObtenerImagenCobroAsync(string token, string tokenQR)
        {
            string? imagen = (await Get($"/cobros/{Q(tokenQR)}/imagen", token)).ImagenQR;
            return string.IsNullOrWhiteSpace(imagen) ? throw Inesperada() : imagen;
        }

        /// <summary>POST /cobros/consultar con {contenido}: la URL leída del QR o solo su token.</summary>
        public async Task<CobroModelo> ConsultarCobroAsync(string token, string contenido)
        {
            return (await Post("/cobros/consultar", token, new { contenido })).Cobro ?? throw Inesperada();
        }

        /// <summary>
        /// POST /pagos sin importe. claveIdempotencia: la genera la pantalla una vez por confirmación y la
        /// reutiliza si reintenta; con la misma clave el servidor devuelve el mismo comprobante.
        /// </summary>
        public async Task<PagoModelo> PagarCobroAsync(string token, string tokenQR, string cuentaOrigen, string claveIdempotencia)
        {
            return (await Post("/pagos", token, new { tokenQR, cuentaOrigen, claveIdempotencia })).Pago ?? throw Inesperada();
        }

        public async Task<CobroModelo> CancelarCobroAsync(string token, string tokenQR)
        {
            return (await Put($"/cobros/{Q(tokenQR)}/cancelar", token, null)).Cobro ?? throw Inesperada();
        }

        public async Task<PagoModelo> ConsultarComprobanteAsync(string token, string referencia)
        {
            return (await Get($"/pagos/{Q(referencia)}", token)).Pago ?? throw Inesperada();
        }

        public async Task<IReadOnlyList<PagoModelo>> HistorialPagosAsync(string token)
        {
            return (await Get("/pagos", token)).Pagos ?? new List<PagoModelo>();
        }

        /// <summary>GET /cobros (todos los que ve la sesión) o /cobros?comercio= para uno solo.</summary>
        public async Task<CobrosModelo> CobrosRecibidosAsync(string token, long? idEstablecimiento)
        {
            string ruta = "/cobros" + (idEstablecimiento == null ? "" : $"?comercio={Q(idEstablecimiento)}");
            return (await Get(ruta, token)).Cobros ?? throw Inesperada();
        }

        // ------------------------------------------------------------------ HTTP

        private static ErrorServicioModelo Inesperada()
        {
            return new ErrorServicioModelo(null, "El servidor devolvió una respuesta inesperada.");
        }

        private static string? Opcional(string? valor)
        {
            return string.IsNullOrWhiteSpace(valor) ? null : valor.Trim();
        }

        private Task<RespuestaJson> Get(string ruta, string token)
        {
            return Enviar(HttpMethod.Get, ruta, token, null);
        }

        private Task<RespuestaJson> Post(string ruta, string? token, object? cuerpo)
        {
            return Enviar(HttpMethod.Post, ruta, token, cuerpo);
        }

        private Task<RespuestaJson> Put(string ruta, string token, object? cuerpo)
        {
            return Enviar(HttpMethod.Put, ruta, token, cuerpo);
        }

        /// <summary>Valor de la ruta o de la query, codificado y con punto decimal.</summary>
        private static string Q(object? valor)
        {
            return Uri.EscapeDataString(Convert.ToString(valor, CultureInfo.InvariantCulture) ?? "");
        }

        /// <summary>
        /// Envía la petición y traduce el resultado. Un estado distinto de 2xx trae el JSON de error con su
        /// código; una falla de red o de tiempo no tiene código (no se sabe si llegó al servidor).
        /// </summary>
        private async Task<RespuestaJson> Enviar(HttpMethod metodo, string ruta, string? token, object? cuerpo)
        {
            string texto;
            int estado;
            try
            {
                using HttpRequestMessage peticion = new(metodo, baseUrl + ruta);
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
            catch (OperationCanceledException ex)
            {
                throw new ErrorServicioModelo("El servidor " + baseUrl + " tardó demasiado en responder.", ex);
            }
            catch (Exception ex) when (ex is HttpRequestException || ex is IOException)
            {
                throw new ErrorServicioModelo("No se pudo comunicar con el servidor " + baseUrl
                    + ". Verifica que WS_EUREKA_NUBE_DOTNET_REST esté iniciado.", ex);
            }
            catch (Exception ex) when (ex is UriFormatException || ex is InvalidOperationException || ex is NotSupportedException)
            {
                throw new ErrorServicioModelo("La URL del servidor (Servidor:Url en appsettings.json) no es válida: " + baseUrl, ex);
            }

            RespuestaJson? json = Leer(texto);
            if (estado < 200 || estado >= 300)
            {
                throw new ErrorServicioModelo(json?.Codigo, json?.Mensaje ?? "El servidor respondió con el código HTTP " + estado + ".");
            }
            return json?.Estado == EstadoOk ? json : throw Inesperada();
        }

        private static RespuestaJson? Leer(string texto)
        {
            try
            {
                return JsonSerializer.Deserialize<RespuestaJson>(texto, Json);
            }
            catch (JsonException)
            {
                return null;
            }
        }

        public void Dispose()
        {
            http.Dispose();
        }

        /// <summary>
        /// RespuestaDto del servidor: los mismos nombres del JSON, con cada objeto leído en el modelo de la web.
        /// Solo llega lo que corresponde a cada operación (el servidor omite los campos nulos).
        /// </summary>
        private sealed class RespuestaJson
        {
            public string? Estado { get; set; }
            public string? Codigo { get; set; }
            public string? Mensaje { get; set; }

            // RF-01: sesión
            public string? Token { get; set; }
            public string? ExpiraEn { get; set; }
            public string? Rol { get; set; }
            public string? CodigoCliente { get; set; }
            public string? CodigoEmpleado { get; set; }
            public string? NombreEmpleado { get; set; }
            public string? CodigoSucursal { get; set; }
            public string? Sucursal { get; set; }

            // RF-03 a RF-08: cuentas y transacciones
            public CuentaModelo? Cuenta { get; set; }
            public List<MovimientoModelo>? Movimientos { get; set; }
            public decimal? NuevoSaldo { get; set; }
            public int? NumeroMovimiento { get; set; }
            public int? NumeroMovimientoDestino { get; set; }
            public List<CuentaModelo>? Cuentas { get; set; }
            public List<TotalMonedaModelo>? Totales { get; set; }

            // RF-09, RF-10: conversión
            public ConversionModelo? Conversion { get; set; }
            public List<SaldoConvertidoModelo>? SaldosConvertidos { get; set; }
            public decimal? TotalConvertido { get; set; }
            public string? Advertencia { get; set; }

            // RF-11 a RF-13: agencias
            public List<AgenciaModelo>? Agencias { get; set; }
            public RutaModelo? Ruta { get; set; }
            public RecomendacionModelo? Recomendacion { get; set; }
            public List<AgenciaDistanciaModelo>? Comparacion { get; set; }

            // RF-14, RF-15: clientes
            public List<ClienteModelo>? Clientes { get; set; }
            public ClienteModelo? Cliente { get; set; }

            // RF-16 a RF-23: comercios, cobros y pagos con QR
            public List<EstablecimientoModelo>? Establecimientos { get; set; }
            public EstablecimientoModelo? Establecimiento { get; set; }
            public CobroModelo? Cobro { get; set; }
            public string? ImagenQR { get; set; }
            public PagoModelo? Pago { get; set; }
            public List<PagoModelo>? Pagos { get; set; }
            public CobrosModelo? Cobros { get; set; }
        }
    }
}
