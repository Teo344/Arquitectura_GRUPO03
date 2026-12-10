using System.Security.Cryptography;
using System.Text.RegularExpressions;
using EurekaNube.Nucleo.Datos;
using EurekaNube.Nucleo.Datos.Entidades;
using EurekaNube.Nucleo.Integracion;
using EurekaNube.Nucleo.Modelo;
using EurekaNube.Nucleo.Seguridad;
using Microsoft.EntityFrameworkCore;

namespace EurekaNube.Nucleo.Servicios;

/// <summary>
/// Cobros QR dinámicos y pagos (RF-17 a RF-23, reglas RQ01-RQ12 del taller).
/// <list type="bullet">
///   <item>El dueño del comercio (CLIENTE) o el ADMINISTRADOR genera un cobro con importe, concepto y
///         vigencia; el QR lleva una URL con un token aleatorio, nada sensible.</item>
///   <item>El CLIENTE consulta el cobro leído y lo paga: el importe sale de la base, nunca de la
///         petición, y el cobro se paga una sola vez.</item>
///   <item>El pago es ACID: idempotencia, bloqueo del cobro y de las dos cuentas en orden, débito
///         011 + crédito 012, cobro PAGADO y comprobante; ante cualquier error, rollback de todo.</item>
/// </list>
/// </summary>
public partial class ServicioPagoQR
{
    public const string RutaResolver = "/PagosQR/Resolver/";
    public const int VigenciaPorDefecto = 15;
    public const int VigenciaMaxima = 60;

    /// <summary>Se ejecuta después del débito y antes del crédito: solo lo usan las pruebas de rollback.</summary>
    private readonly Action? puntoDeFalla;

    public ServicioPagoQR()
    {
    }

    public ServicioPagoQR(Action puntoDeFalla)
    {
        this.puntoDeFalla = puntoDeFalla;
    }

    [GeneratedRegex("^[A-Za-z0-9_-]{8,64}$")]
    private static partial Regex FormatoToken();

    // ------------------------------------------------------------------ Generar, imagen, cancelar

    public CobroDto GenerarCobro(Sesion? sesion, long? idEstablecimiento, decimal? importe, string? concepto,
        int? minutosVigencia)
    {
        Sesion s = ServicioAutorizacion.Exigir(sesion, Rol.ADMINISTRADOR, Rol.CLIENTE);
        decimal monto = Validacion.Importe(importe);
        string? detalle = Validacion.TextoOpcional(concepto, 150);
        int minutos = minutosVigencia is null or 0 ? VigenciaPorDefecto : minutosVigencia.Value;
        if (idEstablecimiento == null || minutos < 1 || minutos > VigenciaMaxima)
        {
            throw new ExcepcionServicio(CodigoError.Data001);
        }
        return Transacciones.EnTransaccion(ctx =>
        {
            Establecimientos comercio = ComercioDe(ctx, s, idEstablecimiento.Value);
            if (comercio.Estado != Estados.Activo)
            {
                throw new ExcepcionServicio(CodigoError.Qr003);
            }
            DateTime ahora = Reloj.Ahora;
            var cobro = new SolicitudesQr
            {
                IdEstablecimiento = comercio.IdEstablecimiento,
                TokenQr = NuevoToken(),
                Importe = monto,
                Moneda = Monedas.Iso(comercio.CuentaReceptoraNavigation.ChrMonecodigo),
                Concepto = detalle,
                FechaCreacion = ahora,
                FechaExpiracion = ahora.AddMinutes(minutos),
                Estado = Estados.Pendiente,
                CreadoPor = s.Usuario,
                IdEstablecimientoNavigation = comercio
            };
            ctx.SolicitudesQr.Add(cobro);
            return ADto(cobro);
        });
    }

    /// <summary>PNG (base64) de un cobro que todavía se puede pagar (PENDIENTE y vigente).</summary>
    public string ObtenerImagenCobro(Sesion? sesion, string? tokenQR)
    {
        Sesion s = ServicioAutorizacion.Exigir(sesion, Rol.ADMINISTRADOR, Rol.CLIENTE);
        string token = Token(tokenQR);
        CobroDto cobro = Transacciones.Consultar(ctx =>
        {
            SolicitudesQr c = Cobro(ctx, token);
            ServicioAutorizacion.ExigirPropio(s, c.IdEstablecimientoNavigation.CodigoClienteDueno);
            return ADto(c);
        });
        ExigirPagable(cobro.Estado);
        return GeneradorQR.PngBase64(cobro.Contenido);
    }

    /// <summary>Solo un cobro PENDIENTE se puede cancelar (QR-004 si ya se pagó o canceló).</summary>
    public CobroDto CancelarCobro(Sesion? sesion, string? tokenQR)
    {
        Sesion s = ServicioAutorizacion.Exigir(sesion, Rol.ADMINISTRADOR, Rol.CLIENTE);
        string token = Token(tokenQR);
        return Transacciones.EnTransaccion(ctx =>
        {
            SolicitudesQr c = BloquearCobro(ctx, token);
            ServicioAutorizacion.ExigirPropio(s, c.IdEstablecimientoNavigation.CodigoClienteDueno);
            if (c.Estado != Estados.Pendiente)
            {
                throw new ExcepcionServicio(CodigoError.Qr004);
            }
            c.Estado = Estados.Cancelado;
            return ADto(c);
        });
    }

    // ------------------------------------------------------------------ Consultar y pagar (cliente)

    /// <summary>
    /// Cobro leído del QR: acepta la URL completa (debe ser de EurekaBank) o solo el token. Devuelve
    /// el estado calculado (EXPIRADO incluido); el pago es el que se bloquea.
    /// </summary>
    public CobroDto ConsultarCobro(Sesion? sesion, string? contenido)
    {
        ServicioAutorizacion.Exigir(sesion, Rol.CLIENTE);
        string token = Token(contenido);
        return Transacciones.Consultar(ctx => ADto(Cobro(ctx, token)));
    }

    /// <summary>
    /// Paga un cobro desde una cuenta propia. No recibe importe: se cobra el guardado. Una segunda
    /// petición con la misma claveIdempotencia devuelve el mismo comprobante sin cobrar otra vez.
    /// </summary>
    public PagoDto PagarCobro(Sesion? sesion, string? tokenQR, string? cuentaOrigen, string? claveIdempotencia)
    {
        Sesion s = ServicioAutorizacion.Exigir(sesion, Rol.CLIENTE);
        string token = Token(tokenQR);
        string cuenta = Validacion.Cuenta(cuentaOrigen);
        string clave = Validacion.Texto(claveIdempotencia, 64);
        try
        {
            return Transacciones.EnTransaccion(ctx => Pagar(ctx, s, token, cuenta, clave));
        }
        catch (ExcepcionServicio e) when (Transacciones.EsDuplicado(e))
        {
            // Dos envíos simultáneos con la misma clave: el índice único dejó pasar solo uno
            return Transacciones.Consultar(ctx => PagoPorClave(ctx, s, clave)) ?? throw new ExcepcionServicio(CodigoError.Qr004);
        }
    }

    private PagoDto Pagar(EurekaBankContext ctx, Sesion s, string token, string cuenta, string clave)
    {
        PagoDto? previo = PagoPorClave(ctx, s, clave);
        if (previo != null)
        {
            return previo;
        }
        // 1. Bloquear el cobro: un segundo pago del mismo cobro espera aquí y luego lo ve PAGADO
        SolicitudesQr cobro = BloquearCobro(ctx, token);
        previo = PagoPorClave(ctx, s, clave);
        if (previo != null)
        {
            return previo;
        }
        // 2. Reglas del cobro y del comercio (RQ01, RQ02, RQ08, RQ12)
        ExigirPagable(EstadoCalculado(cobro));
        Establecimientos comercio = cobro.IdEstablecimientoNavigation;
        if (comercio.Estado != Estados.Activo)
        {
            throw new ExcepcionServicio(CodigoError.Qr003);
        }
        if (cuenta == comercio.CuentaReceptora)
        {
            throw new ExcepcionServicio(CodigoError.Mov003);
        }
        // 3. Bloquear las dos cuentas en orden de código; la de origen debe ser del cliente (RQ05)
        (Cuenta origen, Cuenta destino) = ctx.BloquearEnOrden(cuenta, comercio.CuentaReceptora);
        ServicioAutorizacion.ExigirPropio(s, origen.ChrCliecodigo);
        ServicioTransaccion.Activa(origen);
        ServicioTransaccion.Activa(destino);
        // 4. Moneda y saldo, con el importe guardado (RQ03, RQ07)
        if (Monedas.Iso(origen.ChrMonecodigo) != cobro.Moneda || origen.ChrMonecodigo != destino.ChrMonecodigo)
        {
            throw new ExcepcionServicio(CodigoError.Mov004);
        }
        decimal importe = cobro.Importe;
        decimal saldoOrigen = ServicioTransaccion.Restar(origen.DecCuensaldo, importe);
        decimal saldoDestino = destino.DecCuensaldo + importe;
        Validacion.SaldoMaximo(saldoDestino);
        // 5. Débito y crédito en la misma transacción (RQ09)
        int movDebito = ctx.RegistrarMovimiento(origen, saldoOrigen, s, TipoMovimiento.PagoQr, importe, destino.ChrCuencodigo);
        puntoDeFalla?.Invoke();
        int movCredito = ctx.RegistrarMovimiento(destino, saldoDestino, s, TipoMovimiento.CobroQr, importe, origen.ChrCuencodigo);
        // 6. Cobro PAGADO y comprobante con referencia única (RQ08, RQ10)
        cobro.Estado = Estados.Pagado;
        var pago = new PagosQr
        {
            Referencia = Guid.NewGuid().ToString(),
            IdSolicitud = cobro.IdSolicitud,
            CodigoCliente = s.CodigoCliente!,
            CuentaOrigen = origen.ChrCuencodigo,
            IdEstablecimiento = comercio.IdEstablecimiento,
            CuentaDestino = destino.ChrCuencodigo,
            Importe = importe,
            Moneda = cobro.Moneda,
            Estado = Estados.Completado,
            ClaveIdempotencia = clave,
            MovDebito = movDebito,
            MovCredito = movCredito,
            FechaPago = Reloj.Ahora
        };
        ctx.PagosQr.Add(pago);
        return new PagoDto
        {
            Referencia = pago.Referencia, FechaPago = Formato.FechaHora(pago.FechaPago), CodigoCliente = pago.CodigoCliente,
            Cliente = s.Nombre, CuentaOrigen = pago.CuentaOrigen, IdEstablecimiento = pago.IdEstablecimiento,
            NombreEstablecimiento = comercio.Nombre, CuentaDestino = pago.CuentaDestino, TokenQR = cobro.TokenQr,
            Importe = pago.Importe, Moneda = pago.Moneda, Estado = pago.Estado, MovDebito = movDebito, MovCredito = movCredito
        };
    }

    // ------------------------------------------------------------------ Comprobantes y cobros

    /// <summary>Solo el pagador, el dueño del comercio o el administrador; para los demás, CTA-001.</summary>
    public PagoDto ConsultarComprobante(Sesion? sesion, string? referencia)
    {
        Sesion s = ServicioAutorizacion.Exigir(sesion, Rol.ADMINISTRADOR, Rol.CLIENTE);
        string clave = Validacion.Texto(referencia, 40);
        return Transacciones.Consultar(ctx =>
        {
            PagosQr p = Pagos(ctx).FirstOrDefault(x => x.Referencia == clave) ?? throw new ExcepcionServicio(CodigoError.Cta001);
            if (s.Rol == Rol.CLIENTE && p.CodigoCliente != s.CodigoCliente
                && p.IdEstablecimientoNavigation.CodigoClienteDueno != s.CodigoCliente)
            {
                throw new ExcepcionServicio(CodigoError.Cta001);
            }
            return ADto(p);
        });
    }

    /// <summary>Pagos hechos por el cliente, el más reciente primero.</summary>
    public List<PagoDto> HistorialPagos(Sesion? sesion)
    {
        Sesion s = ServicioAutorizacion.Exigir(sesion, Rol.CLIENTE);
        return Transacciones.Consultar(ctx => Pagos(ctx).Where(p => p.CodigoCliente == s.CodigoCliente)
            .OrderByDescending(p => p.FechaPago).ThenByDescending(p => p.IdPago).AsEnumerable().Select(ADto).ToList());
    }

    /// <summary>
    /// Cobros de los comercios (RF-23) y sus pagos. El administrador ve todos (o el comercio
    /// indicado); un cliente, solo sus comercios. Un cliente sin comercios recibe listas vacías.
    /// </summary>
    public ResumenCobrosDto CobrosRecibidos(Sesion? sesion, long? idEstablecimiento)
    {
        Sesion s = ServicioAutorizacion.Exigir(sesion, Rol.ADMINISTRADOR, Rol.CLIENTE);
        return Transacciones.Consultar(ctx =>
        {
            IQueryable<Establecimientos> comercios = ctx.Establecimientos.AsNoTracking();
            if (s.Rol == Rol.CLIENTE)
            {
                comercios = comercios.Where(e => e.CodigoClienteDueno == s.CodigoCliente);
            }
            if (idEstablecimiento != null)
            {
                if (!comercios.Any(e => e.IdEstablecimiento == idEstablecimiento))
                {
                    throw new ExcepcionServicio(CodigoError.Cta001);
                }
                comercios = comercios.Where(e => e.IdEstablecimiento == idEstablecimiento);
            }
            List<long> ids = comercios.Select(e => e.IdEstablecimiento).ToList();
            List<CobroDto> cobros = ctx.SolicitudesQr.AsNoTracking().Include(c => c.IdEstablecimientoNavigation)
                .Where(c => ids.Contains(c.IdEstablecimiento)).OrderByDescending(c => c.FechaCreacion)
                .AsEnumerable().Select(ADto).ToList();
            List<PagoDto> pagos = Pagos(ctx).Where(p => ids.Contains(p.IdEstablecimiento))
                .OrderByDescending(p => p.FechaPago).AsEnumerable().Select(ADto).ToList();
            return new ResumenCobrosDto { Cantidad = pagos.Count, Total = pagos.Sum(p => p.Importe), Cobros = cobros, Pagos = pagos };
        });
    }

    // ------------------------------------------------------------------ Apoyo

    /// <summary>
    /// Extrae el token del contenido del QR: &lt;UrlBaseQr&gt;/PagosQR/Resolver/&lt;token&gt; (o la
    /// misma ruta en una de las UrlsQrAceptadas) o el token solo. Otra URL, otro dominio o un
    /// formato raro responden QR-001.
    /// </summary>
    public static string Token(string? contenido)
    {
        string texto = contenido?.Trim() ?? "";
        if (texto.StartsWith("http://", StringComparison.OrdinalIgnoreCase) || texto.StartsWith("https://", StringComparison.OrdinalIgnoreCase))
        {
            string prefijo = ConfiguracionNucleo.UrlsQrAceptadas.Prepend(ConfiguracionNucleo.UrlBaseQr)
                .Select(u => u + RutaResolver)
                .FirstOrDefault(p => texto.StartsWith(p, StringComparison.OrdinalIgnoreCase))
                ?? throw new ExcepcionServicio(CodigoError.Qr001);
            texto = texto[prefijo.Length..].TrimEnd('/');
        }
        return FormatoToken().IsMatch(texto) ? texto : throw new ExcepcionServicio(CodigoError.Qr001);
    }

    public static string Contenido(string token) => ConfiguracionNucleo.UrlBaseQr + RutaResolver + token;

    /// <summary>32 bytes aleatorios en Base64Url (43 caracteres): no se pueden adivinar.</summary>
    private static string NuevoToken() => Convert.ToBase64String(RandomNumberGenerator.GetBytes(32))
        .TrimEnd('=').Replace('+', '-').Replace('/', '_');

    private static string EstadoCalculado(SolicitudesQr c) =>
        c.Estado == Estados.Pendiente && c.FechaExpiracion < Reloj.Ahora ? Estados.Expirado : c.Estado;

    private static void ExigirPagable(string estado)
    {
        if (estado == Estados.Expirado)
        {
            throw new ExcepcionServicio(CodigoError.Qr002);
        }
        if (estado != Estados.Pendiente)
        {
            throw new ExcepcionServicio(CodigoError.Qr004);
        }
    }

    /// <summary>El comercio del cobro: el administrador usa cualquiera; un cliente, solo uno suyo (CTA-001).</summary>
    private static Establecimientos ComercioDe(EurekaBankContext ctx, Sesion s, long id)
    {
        Establecimientos comercio = ctx.Establecimientos.Include(e => e.CuentaReceptoraNavigation)
            .FirstOrDefault(e => e.IdEstablecimiento == id) ?? throw new ExcepcionServicio(CodigoError.Cta001);
        ServicioAutorizacion.ExigirPropio(s, comercio.CodigoClienteDueno);
        return comercio;
    }

    private static SolicitudesQr Cobro(EurekaBankContext ctx, string token) =>
        ctx.SolicitudesQr.AsNoTracking().Include(c => c.IdEstablecimientoNavigation)
            .FirstOrDefault(c => c.TokenQr == token) ?? throw new ExcepcionServicio(CodigoError.Qr001);

    /// <summary>Lee el cobro con UPDLOCK + ROWLOCK: dos pagos del mismo cobro se hacen uno tras otro.</summary>
    private static SolicitudesQr BloquearCobro(EurekaBankContext ctx, string token)
    {
        SolicitudesQr cobro = ctx.SolicitudesQr
            .FromSqlInterpolated($"SELECT * FROM solicitudes_qr WITH (UPDLOCK, ROWLOCK) WHERE token_qr = {token}")
            .AsTracking().SingleOrDefault() ?? throw new ExcepcionServicio(CodigoError.Qr001);
        ctx.Entry(cobro).Reference(c => c.IdEstablecimientoNavigation).Load();
        return cobro;
    }

    private static IQueryable<PagosQr> Pagos(EurekaBankContext ctx) => ctx.PagosQr.AsNoTracking()
        .Include(p => p.IdEstablecimientoNavigation)
        .Include(p => p.IdSolicitudNavigation)
        .Include(p => p.CodigoClienteNavigation);

    private static PagoDto? PagoPorClave(EurekaBankContext ctx, Sesion s, string clave)
    {
        PagosQr? pago = Pagos(ctx).FirstOrDefault(p => p.ClaveIdempotencia == clave);
        if (pago == null)
        {
            return null;
        }
        // La clave es de otro cliente: no se revela su comprobante
        return pago.CodigoCliente == s.CodigoCliente ? ADto(pago) : throw new ExcepcionServicio(CodigoError.Data001);
    }

    private static CobroDto ADto(SolicitudesQr c) => new()
    {
        TokenQR = c.TokenQr, Contenido = Contenido(c.TokenQr), IdEstablecimiento = c.IdEstablecimiento,
        NombreEstablecimiento = c.IdEstablecimientoNavigation?.Nombre ?? "", Importe = c.Importe, Moneda = c.Moneda,
        Concepto = c.Concepto, FechaCreacion = Formato.FechaHora(c.FechaCreacion),
        FechaExpiracion = Formato.FechaHora(c.FechaExpiracion), Estado = EstadoCalculado(c)
    };

    private static PagoDto ADto(PagosQr p) => new()
    {
        Referencia = p.Referencia, FechaPago = Formato.FechaHora(p.FechaPago), CodigoCliente = p.CodigoCliente,
        Cliente = EurekaBankContext.NombreCompleto(p.CodigoClienteNavigation), CuentaOrigen = p.CuentaOrigen,
        IdEstablecimiento = p.IdEstablecimiento, NombreEstablecimiento = p.IdEstablecimientoNavigation?.Nombre ?? "",
        CuentaDestino = p.CuentaDestino, TokenQR = p.IdSolicitudNavigation?.TokenQr ?? "", Importe = p.Importe,
        Moneda = p.Moneda, Estado = p.Estado, MovDebito = p.MovDebito, MovCredito = p.MovCredito
    };
}
